"""Assemble and push the Spring Boot app to a Hugging Face Docker Space."""
import os
import shutil
import tempfile
from pathlib import Path

from huggingface_hub import HfApi

ROOT = Path(__file__).resolve().parents[2]  # repository root
HF_DIR = ROOT / "deploy" / "hf"

api = HfApi(token=os.environ["HF_TOKEN"])
username = api.whoami()["name"]
REPO_ID = f"{username}/zhaoqing-tourism"
api.create_repo(
    repo_id=REPO_ID,
    repo_type="space",
    space_sdk="docker",
    exist_ok=True,
    private=False,
)

with tempfile.TemporaryDirectory(prefix="hf-space-") as tmp:
    stage = Path(tmp)
    for name in ["pom.xml", "mvnw", "mvnw.cmd", ".mvn", "src"]:
        src = ROOT / name
        dst = stage / name
        if src.is_dir():
            shutil.copytree(src, dst, ignore=shutil.ignore_patterns("target", "__pycache__"))
        elif src.is_file():
            shutil.copy2(src, dst)
    shutil.copy2(HF_DIR / "Dockerfile", stage / "Dockerfile")
    shutil.copy2(HF_DIR / "README.md", stage / "README.md")

    api.upload_folder(
        repo_id=REPO_ID,
        repo_type="space",
        folder_path=str(stage),
        commit_message="Deploy 肇庆文旅 Spring Boot application",
    )

print(f"SPACE_URL=https://huggingface.co/spaces/{REPO_ID}")
