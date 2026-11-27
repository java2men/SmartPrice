import os
import shutil
from pathlib import Path

# === НАСТРОЙКИ ===
PROJECT_ROOT = Path(".")
OUTPUT_DIR = Path("./ai_context_parts")
MAX_CHARS_PER_PART = 180_000
FILES_PER_FOLDER = 10  # Максимум файлов в одной папке для загрузки

# Игнорируемые директории
IGNORE_DIRS = {
    ".git", ".gradle", ".idea", ".cxx", "build", "__pycache__",
    "node_modules", "captures", "jniLibs", "ffmpeg", "quickjs",
    "icons", "include", "mimalloc", "cpython", "bak",
    "test", "androidTest", "gradle"
}

# Игнорируемые пути (относительно корня проекта)
IGNORE_PATH_PARTS = {
    "src/main/assets/python",
    "src/main/assets/lib",
    "src/main/cpp/include",
}

IGNORE_FILES = {
    "gradlew", "gradlew.bat", "local.properties", ".DS_Store",
    "CMakeCache.txt", "compile_commands.json"
}

ALLOWED_EXTENSIONS = {
    ".kt", ".java", ".py", ".c", ".cpp", ".h",
    ".xml", ".gradle", ".kts", ".pro", ".cmake"
}


def should_skip_path(rel_path: str) -> bool:
    for blocked in IGNORE_PATH_PARTS:
        if blocked in rel_path:
            return True
    return False


def collect_files(root: Path) -> list[Path]:
    collected = []
    for current_root, dirs, files in os.walk(root):
        dirs[:] = sorted([
            d for d in dirs
            if d not in IGNORE_DIRS and not d.startswith(".")
        ])
        
        for file_name in sorted(files):
            if file_name in IGNORE_FILES:
                continue
            file_path = Path(current_root) / file_name
            if OUTPUT_DIR.resolve() in file_path.resolve().parents:
                continue
            
            rel_posix = file_path.relative_to(root).as_posix()
            if should_skip_path(rel_posix):
                continue

            if file_path.suffix.lower() in ALLOWED_EXTENSIONS or file_name == "CMakeLists.txt":
                collected.append(file_path)
    return collected


def build_tree_header(files: list[Path], root: Path) -> str:
    lines = ["=== ФАЙЛЫ В ЭТОЙ ЧАСТИ ==="]
    for f in files:
        lines.append(f"  - {f.relative_to(root).as_posix()}")
    lines.append("=" * 30 + "\n\n")
    return "\n".join(lines)


def clean_output_dir(out_dir: Path):
    if not out_dir.exists():
        out_dir.mkdir(parents=True, exist_ok=True)
        return
    for item in out_dir.iterdir():
        if item.is_dir() and item.name.startswith("batch_"):
            shutil.rmtree(item)
        elif item.is_file() and item.name.startswith("project_part_"):
            item.unlink()


def pack_project():
    root = PROJECT_ROOT.resolve()
    clean_output_dir(OUTPUT_DIR)

    all_files = collect_files(root)
    if not all_files:
        print("Не найдено подходящих файлов.")
        return

    parts: list[list[tuple[Path, str]]] = []
    current_part: list[tuple[Path, str]] = []
    current_size = 0

    for file_path in all_files:
        rel_path = file_path.relative_to(root).as_posix()
        try:
            content = file_path.read_text(encoding="utf-8", errors="replace")
        except Exception as e:
            print(f"Пропущен {rel_path}: {e}")
            continue

        block = f"--- ФАЙЛ: {rel_path} ---\n{content}\n\n"
        block_len = len(block)

        if current_part and (current_size + block_len > MAX_CHARS_PER_PART):
            parts.append(current_part)
            current_part = []
            current_size = 0

        current_part.append((file_path, block))
        current_size += block_len

    if current_part:
        parts.append(current_part)

    total_parts = len(parts)
    total_batches = (total_parts + FILES_PER_FOLDER - 1) // FILES_PER_FOLDER

    for idx, part_items in enumerate(parts, start=1):
        batch_num = (idx - 1) // FILES_PER_FOLDER + 1
        batch_dir = OUTPUT_DIR / f"batch_{batch_num:02d}"
        batch_dir.mkdir(parents=True, exist_ok=True)

        part_files = [item[0] for item in part_items]
        header = (
            f"ЧАСТЬ {idx} ИЗ {total_parts} (ПАПКА {batch_num} ИЗ {total_batches})\n"
            + build_tree_header(part_files, root)
        )
        body = "".join(item[1] for item in part_items)

        out_file = batch_dir / f"project_part_{idx:02d}_of_{total_parts:02d}.txt"
        out_file.write_text(header + body, encoding="utf-8")
        print(f"[{batch_dir.name}] Создан: {out_file.name} ({len(part_files)} файлов, {len(header) + len(body)} символов)")


if __name__ == "__main__":
    pack_project()
