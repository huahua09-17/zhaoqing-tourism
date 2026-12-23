package com.zhaoqing.tourism.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhaoqing.tourism.entity.ShopCart;
import com.zhaoqing.tourism.entity.ShopOrder;
import com.zhaoqing.tourism.entity.ShopOrderItem;
import com.zhaoqing.tourism.entity.ShopProduct;
import com.zhaoqing.tourism.messaging.MessageBus;
import com.zhaoqing.tourism.repository.*;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 肇庆文旅购物商城业务服务：商品检索（Caffeine 缓存）、购物车、下单结算、订单管理。
 * 下单后通过消息总线异步投递 shop.order.created 事件，由消费者生成站内通知。
 */
@Service
public class ShopService {

    private final ShopProductRepository productRepository;
    private final ShopCartRepository cartRepository;
    private final ShopOrderRepository orderRepository;
    private final ShopOrderItemRepository orderItemRepository;
    private final MessageBus messageBus;
    private final ObjectMapper objectMapper;

    public ShopService(ShopProductRepository productRepository,
                       ShopCartRepository cartRepository,
                       ShopOrderRepository orderRepository,
                       ShopOrderItemRepository orderItemRepository,
                       MessageBus messageBus,
                       ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.messageBus = messageBus;
        this.objectMapper = objectMapper;
    }

    @Cacheable(value = "products", key = "#category + ':' + #keyword")
    @Transactional(readOnly = true)
    public List<ShopProduct> listProducts(String category, String keyword) {
        boolean hasCategory = category != null && !category.isBlank() && !"全部".equals(category);
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (hasCategory && hasKeyword) {
            return productRepository.search(keyword.trim()).stream()
                    .filter(p -> category.equals(p.getCategory())).toList();
        }
        if (hasCategory) {
            return productRepository.findByCategoryAndStatusOrderBySalesDesc(category.trim(), "ACTIVE");
        }
        if (hasKeyword) {
            return productRepository.search(keyword.trim());
        }
        return productRepository.findByStatusOrderBySalesDesc("ACTIVE");
    }

    @Cacheable(value = "products", key = "'featured'")
    @Transactional(readOnly = true)
    public List<ShopProduct> featuredProducts() {
        return productRepository.findTop4ByStatusOrderBySalesDesc("ACTIVE");
    }

    @Transactional(readOnly = true)
    public ShopProduct getProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("商品不存在"));
    }

    @Transactional
    public void addToCart(Long userId, Long productId, int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("购买数量必须大于 0");
        ShopProduct product = getProduct(productId);
        if (!"ACTIVE".equals(product.getStatus())) throw new IllegalArgumentException("该商品已下架");
        if (product.getStock() < quantity) throw new IllegalArgumentException("库存不足，当前仅剩 " + product.getStock() + " 件");
        ShopCart cart = cartRepository.findByUserIdAndProductId(userId, productId).orElseGet(() -> {
            ShopCart c = new ShopCart();
            c.setUserId(userId);
            c.setProduct(product);
            c.setQuantity(0);
            return c;
        });
        int next = cart.getQuantity() + quantity;
        if (next > product.getStock()) throw new IllegalArgumentException("购物车数量超过库存上限");
        cart.setQuantity(next);
        cart.setCreatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    @Transactional(readOnly = true)
    public List<ShopCart> cartItems(Long userId) {
        return cartRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public int cartCount(Long userId) {
        return cartItems(userId).stream().mapToInt(ShopCart::getQuantity).sum();
    }

    @Transactional
    public void updateCartQuantity(Long userId, Long cartId, int quantity) {
        ShopCart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("购物车条目不存在"));
        if (!cart.getUserId().equals(userId)) throw new IllegalArgumentException("无权操作他人购物车");
        if (quantity <= 0) {
            cartRepository.delete(cart);
            return;
        }
        if (quantity > cart.getProduct().getStock()) {
            throw new IllegalArgumentException("库存不足，当前仅剩 " + cart.getProduct().getStock() + " 件");
        }
        cart.setQuantity(quantity);
        cartRepository.save(cart);
    }

    @Transactional
    public void removeCartItem(Long userId, Long cartId) {
        ShopCart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("购物车条目不存在"));
        if (!cart.getUserId().equals(userId)) throw new IllegalArgumentException("无权操作他人购物车");
        cartRepository.delete(cart);
    }

    @Transactional
    public ShopOrder checkout(Long userId, String receiverName, String receiverPhone, String address, String remark) {
        List<ShopCart> items = cartItems(userId);
        if (items.isEmpty()) throw new IllegalArgumentException("购物车为空，请先挑选商品");
        if (receiverName == null || receiverName.isBlank()) throw new IllegalArgumentException("请填写收货人姓名");
        if (receiverPhone == null || receiverPhone.isBlank()) throw new IllegalArgumentException("请填写联系电话");
        if (address == null || address.isBlank()) throw new IllegalArgumentException("请填写收货地址");

        BigDecimal total = BigDecimal.ZERO;
        for (ShopCart c : items) {
            ShopProduct p = c.getProduct();
            if (!"ACTIVE".equals(p.getStatus())) throw new IllegalArgumentException("商品「" + p.getName() + "」已下架");
            if (p.getStock() < c.getQuantity()) throw new IllegalArgumentException("商品「" + p.getName() + "」库存不足");
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(c.getQuantity())));
        }

        ShopOrder order = new ShopOrder();
        order.setOrderNo("S" + LocalDateTime.now().getYear()
                + String.format("%02d%02d", LocalDateTime.now().getMonthValue(), LocalDateTime.now().getDayOfMonth())
                + String.format("%04d", (int) (Math.random() * 9000) + 1000) + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setReceiverName(receiverName.trim());
        order.setReceiverPhone(receiverPhone.trim());
        order.setAddress(address.trim());
        order.setRemark(remark == null ? "" : remark.trim());
        order.setStatus("PAID");
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        for (ShopCart c : items) {
            ShopProduct p = c.getProduct();
            p.setStock(p.getStock() - c.getQuantity());
            p.setSales(p.getSales() + c.getQuantity());
            productRepository.save(p);

            ShopOrderItem oi = new ShopOrderItem();
            oi.setOrder(order);
            oi.setProductId(p.getId());
            oi.setProductName(p.getName());
            oi.setUnitPrice(p.getPrice());
            oi.setQuantity(c.getQuantity());
            oi.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(c.getQuantity())));
            oi.setImageUrl(p.getImageUrl());
            orderItemRepository.save(oi);
        }
        cartRepository.deleteAll(items);

        try {
            messageBus.publish("shop.order.created", objectMapper.writeValueAsString(Map.of(
                    "orderNo", order.getOrderNo(),
                    "userId", userId,
                    "totalAmount", total.toPlainString())));
        } catch (Exception ex) {
            // 消息投递异常不影响订单落库
        }
        return order;
    }

    @Transactional(readOnly = true)
    public List<ShopOrder> myOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<ShopOrder> allOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        ShopOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
        order.setStatus(status);
        orderRepository.save(order);
        try {
            messageBus.publish("shop.order.updated", objectMapper.writeValueAsString(Map.of(
                    "orderNo", order.getOrderNo(),
                    "userId", order.getUserId(),
                    "status", status)));
        } catch (Exception ignored) {
        }
    }

    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public ShopProduct saveProduct(ShopProduct product) {
        return productRepository.save(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ShopProduct> allProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public long orderCount() { return orderRepository.count(); }

    @Transactional(readOnly = true)
    public BigDecimal salesTotal() {
        return orderRepository.findAll().stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .map(ShopOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
