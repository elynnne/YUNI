#!/usr/bin/env python3
"""
YeditepeKulup statik doğrulama betiği.

Android SDK/Gradle olmayan ortamlarda derleme öncesi hataları yakalamak için:
  (a) paket bildirimi <-> klasör yolu eşleşmesi
  (b) kullanılmayan importlar ve bilinen API'ler için eksik importlar
  (c) R.drawable.* / R.mipmap.* referanslarının res/ altında varlığı
  (d) deneysel API'lerin @OptIn ile kullanılması
  (e) TODO / FIXME / "..." / yarım bırakma ifadelerinin olmaması
Ek kontroller:
  - tree-sitter-kotlin ile sözdizimi (ERROR/MISSING düğümü yok)   [pip install tree-sitter tree-sitter-kotlin]
  - strings().xxx ve LocalAppColors.current.xxx üyelerinin gerçekten tanımlı olması
  - proje içi fonksiyon/sınıf çağrılarındaki isimli parametrelerin tanımda bulunması
  - veri seti sayıları (71 bölüm, 57 kulüp, kulüp kimlikleri firestore.rules / SeedEvents / DemoAccounts ile tutarlı)

Kullanım:  python3 tools/verify_project.py [proje_kök_dizini]
Çıkış kodu: 0 = sorun yok, 1 = sorun bulundu.
"""
import os
import re
import sys
from collections import defaultdict

ROOT = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), ".."))
SRC = os.path.join(ROOT, "app", "src", "main", "java")
RES = os.path.join(ROOT, "app", "src", "main", "res")
BASE_PACKAGE = "com.acm431.yeditepekulup"

problems = []


def problem(kind, path, message):
    problems.append((kind, os.path.relpath(path, ROOT), message))


def read(path):
    with open(path, encoding="utf-8") as handle:
        return handle.read()


kt_files = []
for directory, _, files in os.walk(SRC):
    for name in files:
        if name.endswith(".kt"):
            kt_files.append(os.path.join(directory, name))
kt_files.sort()

xml_files = []
for directory, _, files in os.walk(os.path.join(ROOT, "app", "src", "main")):
    for name in files:
        if name.endswith(".xml"):
            xml_files.append(os.path.join(directory, name))


def strip_strings_and_comments(code):
    """String, karakter ve yorum içeriklerini boşlukla değiştirir (satır yapısı korunur)."""
    out = []
    i, n = 0, len(code)
    while i < n:
        c = code[i]
        if code.startswith("//", i):
            j = code.find("\n", i)
            j = n if j == -1 else j
            out.append(" " * (j - i))
            i = j
        elif code.startswith("/*", i):
            j = code.find("*/", i + 2)
            j = n if j == -1 else j + 2
            out.append(re.sub(r"[^\n]", " ", code[i:j]))
            i = j
        elif code.startswith('"""', i):
            j = code.find('"""', i + 3)
            j = n if j == -1 else j + 3
            out.append('"' + re.sub(r"[^\n]", " ", code[i + 1:j - 1]) + '"')
            i = j
        elif c == '"':
            j = i + 1
            buf = []
            while j < n and code[j] != '"':
                if code[j] == "\\":
                    buf.append("  ")
                    j += 2
                    continue
                if code.startswith("${", j):
                    depth = 0
                    k = j
                    while k < n:
                        if code[k] == "{":
                            depth += 1
                        elif code[k] == "}":
                            depth -= 1
                            if depth == 0:
                                break
                        k += 1
                    buf.append(" " + strip_strings_and_comments(code[j + 1:k + 1]))
                    j = k + 1
                    continue
                buf.append(" ")
                j += 1
            out.append('"' + "".join(buf) + '"')
            i = j + 1
        elif c == "'" and i + 2 < n and (code[i + 2] == "'" or code[i + 1] == "\\"):
            j = code.find("'", i + 2 if code[i + 1] != "\\" else i + 3)
            out.append("' '" + " " * max(0, j - i - 2))
            i = j + 1
        else:
            out.append(c)
            i += 1
    return "".join(out)


# ----------------------------------------------------------------------
# Proje içi bildirim indeksi
# ----------------------------------------------------------------------
declarations = defaultdict(set)          # paket -> isimler
signatures = defaultdict(list)           # isim -> [parametre isim kümeleri]
file_info = {}

TOP_DECL = re.compile(
    r"^(?:@\w+(?:\([^)]*\))?\s+)*(?:(?:private|internal|public|inline|data|sealed|enum|abstract|open|operator|infix|suspend)\s+)*"
    r"(?:class|object|interface|fun|val|var|typealias)\s+(?:<[^>]*>\s*)?(?:[\w.<>?, ]+\.)?(\w+)",
    re.M,
)


def extract_params(text, start):
    """text[start] == '(' için eşleşen parantezin içindeki üst düzey parametre adlarını döndürür."""
    depth = 0
    i = start
    while i < len(text):
        ch = text[i]
        if ch in "([{<" and not (ch == "<" and text[i - 1] == "-"):
            if ch in "([{":
                depth += 1
        elif ch in ")]}":
            depth -= 1
            if depth == 0:
                break
        i += 1
    inner = text[start + 1:i]
    names = set()
    level = 0
    token = ""
    parts = []
    previous = ""
    for ch in inner:
        if ch in "([{<":
            level += 1
        elif ch in ")]}" or (ch == ">" and previous != "-"):
            level -= 1
        if ch == "," and level == 0:
            parts.append(token)
            token = ""
        else:
            token += ch
        previous = ch
    parts.append(token)
    for part in parts:
        m = re.match(r"\s*(?:@\w+\s+)*(?:(?:private|public|internal|override)\s+)?(?:(?:val|var)\s+)?(\w+)\s*:", part)
        if m:
            names.add(m.group(1))
    return names, i


for path in kt_files:
    code = read(path)
    clean = strip_strings_and_comments(code)
    package_match = re.search(r"^package\s+([\w.]+)", code, re.M)
    package = package_match.group(1) if package_match else ""
    file_info[path] = (code, clean, package)
    for m in TOP_DECL.finditer(clean):
        line_start = clean.rfind("\n", 0, m.start()) + 1
        if m.start() == line_start:  # yalnızca en üst düzey (girintisiz)
            declarations[package].add(m.group(1))
    for m in re.finditer(r"\b(?:fun|class)\s+(?:<[^>]*>\s*)?(?:[\w.]+\.)?(\w+)\s*(?:private\s+constructor\s*)?\(", clean):
        params, _ = extract_params(clean, m.end() - 1)
        signatures[m.group(1)].append(params)
    # iç içe sınıf / sealed alt türleri (ör. AuthDialog.Error)
    for m in re.finditer(r"^\s+(?:data\s+)?(?:class|object)\s+(\w+)", clean, re.M):
        declarations[package + "#nested"].add(m.group(1))

all_project_symbols = {}
for package, names in declarations.items():
    if package.endswith("#nested"):
        continue
    for name in names:
        all_project_symbols.setdefault(name, set()).add(package)

# ----------------------------------------------------------------------
# (a) paket <-> klasör
# ----------------------------------------------------------------------
for path in kt_files:
    _, _, package = file_info[path]
    expected = os.path.relpath(os.path.dirname(path), SRC).replace(os.sep, ".")
    if package != expected:
        problem("paket", path, f"package '{package}' klasörle ('{expected}') eşleşmiyor")
    if not package.startswith(BASE_PACKAGE):
        problem("paket", path, f"paket {BASE_PACKAGE} altında değil")

# ----------------------------------------------------------------------
# (b) importlar
# ----------------------------------------------------------------------
KOTLIN_BUILTINS = set("""
String Int Long Boolean Float Double Unit Any Nothing Char CharSequence Byte Short Number Array List Map Set MutableList
MutableMap MutableSet Pair Triple Exception Throwable IllegalStateException IllegalArgumentException Comparable Iterable
Collection Sequence StringBuilder Regex Result Lazy Deprecated Suppress JvmStatic JvmField Volatile Synchronized
LinkedHashMap HashMap HashSet ArrayList Enum Annotation Function Override OptIn Target Retention RuntimeException
System Math Thread Runnable Object Integer Character
""".split())

# Bilinen API'ler: basit ad -> gerekli import (yalnızca sıkça yanlış yapılanlar)
KNOWN_FUNCTION_IMPORTS = {
    "remember": "androidx.compose.runtime.remember",
    "mutableStateOf": "androidx.compose.runtime.mutableStateOf",
    "rememberSaveable": "androidx.compose.runtime.saveable.rememberSaveable",
    "collectAsStateWithLifecycle": "androidx.lifecycle.compose.collectAsStateWithLifecycle",
    "painterResource": "androidx.compose.ui.res.painterResource",
    "rememberScrollState": "androidx.compose.foundation.rememberScrollState",
    "verticalScroll": "androidx.compose.foundation.verticalScroll",
    "rememberNavController": "androidx.navigation.compose.rememberNavController",
    "currentBackStackEntryAsState": "androidx.navigation.compose.currentBackStackEntryAsState",
    "navArgument": "androidx.navigation.navArgument",
    "composable": "androidx.navigation.compose.composable",
    "padding": "androidx.compose.foundation.layout.padding",
    "fillMaxSize": "androidx.compose.foundation.layout.fillMaxSize",
    "fillMaxWidth": "androidx.compose.foundation.layout.fillMaxWidth",
    "fillMaxHeight": "androidx.compose.foundation.layout.fillMaxHeight",
    "size": "androidx.compose.foundation.layout.size",
    "height": "androidx.compose.foundation.layout.height",
    "width": "androidx.compose.foundation.layout.width",
    "heightIn": "androidx.compose.foundation.layout.heightIn",
    "statusBarsPadding": "androidx.compose.foundation.layout.statusBarsPadding",
    "systemBarsPadding": "androidx.compose.foundation.layout.systemBarsPadding",
    "imePadding": "androidx.compose.foundation.layout.imePadding",
    "background": "androidx.compose.foundation.background",
    "border": "androidx.compose.foundation.border",
    "clickable": "androidx.compose.foundation.clickable",
    "clip": "androidx.compose.ui.draw.clip",
    "shadow": "androidx.compose.ui.draw.shadow",
    "graphicsLayer": "androidx.compose.ui.graphics.graphicsLayer",
    "semantics": "androidx.compose.ui.semantics.semantics",
    "tween": "androidx.compose.animation.core.tween",
    "fadeIn": "androidx.compose.animation.fadeIn",
    "slideInVertically": "androidx.compose.animation.slideInVertically",
    "staticCompositionLocalOf": "androidx.compose.runtime.staticCompositionLocalOf",
    "lightColorScheme": "androidx.compose.material3.lightColorScheme",
    "darkColorScheme": "androidx.compose.material3.darkColorScheme",
    "viewModel": "androidx.lifecycle.viewmodel.compose.viewModel",
    "enableEdgeToEdge": "androidx.activity.enableEdgeToEdge",
    "setContent": "androidx.activity.compose.setContent",
    "stateIn": "kotlinx.coroutines.flow.stateIn",
    "asStateFlow": "kotlinx.coroutines.flow.asStateFlow",
    "receiveAsFlow": "kotlinx.coroutines.flow.receiveAsFlow",
    "callbackFlow": "kotlinx.coroutines.flow.callbackFlow",
    "awaitClose": "kotlinx.coroutines.channels.awaitClose",
    "flatMapLatest": "kotlinx.coroutines.flow.flatMapLatest",
    "distinctUntilChanged": "kotlinx.coroutines.flow.distinctUntilChanged",
    "flowOf": "kotlinx.coroutines.flow.flowOf",
    "rememberDatePickerState": "androidx.compose.material3.rememberDatePickerState",
    "rememberTimePickerState": "androidx.compose.material3.rememberTimePickerState",
    "findStartDestination": "androidx.navigation.NavGraph.Companion.findStartDestination",
    "withLock": "kotlinx.coroutines.sync.withLock",
    "isSystemInDarkTheme": "androidx.compose.foundation.isSystemInDarkTheme",
    "items": "androidx.compose.foundation.lazy.items",
}
# "by" delegasyonu için getValue/setValue
DELEGATE_IMPORTS = ("androidx.compose.runtime.getValue", "androidx.compose.runtime.setValue")

for path in kt_files:
    code, clean, package = file_info[path]
    imports = re.findall(r"^import\s+([\w.]+)(?:\s+as\s+(\w+))?", code, re.M)
    body = re.sub(r"^(package|import)\s+.*$", "", clean, flags=re.M)
    imported_simple = {}
    for full, alias in imports:
        imported_simple[alias or full.split(".")[-1]] = full
    # kullanılmayan importlar
    for simple, full in imported_simple.items():
        if simple in ("getValue", "setValue"):
            if not re.search(r"\bby\s+", body):
                problem("import", path, f"kullanılmayan import: {full}")
            elif simple == "setValue" and not re.search(r"\bvar\s+\w+\s+by\b", body):
                problem("import", path, f"kullanılmayan import (var ... by yok): {full}")
            continue
        if not re.search(r"(?<![\w$])" + re.escape(simple) + r"(?![\w$])", body):
            problem("import", path, f"kullanılmayan import: {full}")
        # proje içi import -> gerçekten var mı?
        if full.startswith(BASE_PACKAGE) and full != BASE_PACKAGE + ".R":
            pkg, name = full.rsplit(".", 1)
            if name not in declarations.get(pkg, set()):
                problem("import", path, f"proje içinde bulunamayan sembol: {full}")
    # delegasyon importları
    if re.search(r"\bval\s+\w+\s+by\s+(?!lazy)", body) and "androidx.compose.runtime.getValue" not in imported_simple.values():
        if "collectAsState" in body or "mutableStateOf" in body or "rememberSaveable" in body:
            problem("import", path, "'by' delegasyonu için androidx.compose.runtime.getValue eksik")
    if re.search(r"\bvar\s+\w+\s+by\s+", body) and "androidx.compose.runtime.setValue" not in imported_simple.values():
        problem("import", path, "'var ... by' için androidx.compose.runtime.setValue eksik")
    # bilinen fonksiyonlar için eksik import
    same_package_symbols = declarations.get(package, set())
    for name, required in KNOWN_FUNCTION_IMPORTS.items():
        pattern = r"(?<![\w$])" + re.escape(name) + r"\s*(?:\(|\{|<)"
        if name in ("size", "height", "width", "padding", "background", "border", "clip", "items", "composable"):
            pattern = r"(?:\.|^\s*|\b)" + re.escape(name) + r"\s*\("
            if name in ("size", "height", "width", "padding", "background", "border", "clip"):
                pattern = r"\." + re.escape(name) + r"\s*\("
            if name == "items":
                pattern = r"(?<![\w.])items\s*\(\s*[\w.]+\s*(?:,|\))"
        if re.search(pattern, body, re.M):
            if name == "items" and "LazyColumn" not in body and "LazyRow" not in body:
                continue
            if required not in imported_simple.values() and name not in same_package_symbols:
                # ".size(" ayrıca DrawScope / koleksiyon üyesi olabilir: Modifier zinciri mi kontrol et
                if name in ("size", "height", "width") and not re.search(r"Modifier[\s\S]{0,400}\." + name + r"\(", body):
                    continue
                problem("import", path, f"'{name}' kullanılıyor ancak {required} import edilmemiş")
    # büyük harfli semboller: import / aynı paket / builtin / dosya içi tanım
    local_decls = set(re.findall(r"\b(?:class|object|interface|typealias|enum class)\s+(\w+)", body))
    local_decls |= set(re.findall(r"<\s*(\w+)\s*(?::[^>]*)?>", body))
    for m in re.finditer(r"(?<![\w.$@])@?([A-Z][A-Za-z0-9_]*)\b", body):
        name = m.group(1)
        if len(name) == 1 or name.isupper() and "_" in name:
            continue
        if name in KOTLIN_BUILTINS or name in imported_simple or name in local_decls or name in same_package_symbols:
            continue
        if name in declarations.get(package + "#nested", set()):
            continue
        if name == "R" or name == "BuildConfig":
            continue
        # sabitler (ör. MAX_LENGTH) ve enum girdileri
        if name.isupper():
            continue
        problem("import", path, f"çözümlenemeyen sembol: {name} (import eksik olabilir)")

# ----------------------------------------------------------------------
# (c) R.drawable / R.mipmap
# ----------------------------------------------------------------------
def resource_exists(kind, name):
    for directory in os.listdir(RES):
        if directory == kind or directory.startswith(kind + "-"):
            for file in os.listdir(os.path.join(RES, directory)):
                if os.path.splitext(file)[0] == name:
                    return True
    return False


for path in kt_files:
    code, clean, _ = file_info[path]
    for kind, name in re.findall(r"\bR\.(drawable|mipmap|string|color)\.(\w+)", clean):
        if kind in ("drawable", "mipmap") and not resource_exists(kind, name):
            problem("kaynak", path, f"R.{kind}.{name} res/ altında yok")
for path in xml_files:
    for kind, name in re.findall(r"@(drawable|mipmap|color|string|style)/([\w.]+)", read(path)):
        if kind in ("drawable", "mipmap") and not resource_exists(kind, name):
            problem("kaynak", path, f"@{kind}/{name} res/ altında yok")
        if kind == "color":
            values = "".join(read(os.path.join(RES, d, f)) for d in os.listdir(RES) if d.startswith("values") for f in os.listdir(os.path.join(RES, d)))
            if f'name="{name}"' not in values:
                problem("kaynak", path, f"@color/{name} tanımlı değil")

# ----------------------------------------------------------------------
# (d) deneysel API'ler @OptIn ile mi?
# ----------------------------------------------------------------------
EXPERIMENTAL = {
    "ExperimentalMaterial3Api": ["DatePicker", "DatePickerDialog", "rememberDatePickerState", "TimePicker",
                                 "rememberTimePickerState", "SelectableDates", "TopAppBar", "CenterAlignedTopAppBar",
                                 "ExposedDropdownMenuBox", "ModalBottomSheet", "SearchBar", "TooltipBox",
                                 "SegmentedButton", "PullToRefreshBox", "DatePickerDefaults", "TimePickerDefaults"],
    "ExperimentalCoroutinesApi": ["flatMapLatest", "mapLatest"],
    "ExperimentalLayoutApi": ["FlowRow", "FlowColumn"],
}
for path in kt_files:
    code, clean, _ = file_info[path]
    lines = clean.split("\n")
    raw_lines = code.split("\n")
    for marker, apis in EXPERIMENTAL.items():
        for api in apis:
            for m in re.finditer(r"(?<![\w.])" + api + r"\b", clean):
                line_index = clean.count("\n", 0, m.start())
                if raw_lines[line_index].lstrip().startswith("import "):
                    continue
                # en yakın üst düzey bildirim ve üstündeki anotasyonlar
                j = line_index
                while j >= 0 and not re.match(r"^(?:private |internal |public )?(?:fun|class|object|val)\b", lines[j]):
                    j -= 1
                annotated = False
                k = j - 1
                while k >= 0 and (lines[k].startswith("@") or lines[k].strip() == ""):
                    if f"@OptIn({marker}::class" in raw_lines[k]:
                        annotated = True
                    k -= 1
                if j >= 0 and f"@OptIn({marker}::class" in raw_lines[j]:
                    annotated = True
                if not annotated:
                    problem("optin", path, f"{api} kullanımı @OptIn({marker}::class) olmadan (satır {line_index + 1})")

# ----------------------------------------------------------------------
# (e) TODO / ... / yarım bırakma ifadeleri
# ----------------------------------------------------------------------
FORBIDDEN = [r"\bTODO\b", r"\bFIXME\b", r"\.\.\.", r"burayı doldurun", r"benzer şekilde devam", r"kısalık için", r"NotImplementedError"]
for path in kt_files + xml_files + [os.path.join(ROOT, "firestore.rules")] + [
    os.path.join(ROOT, f) for f in ("build.gradle.kts", "settings.gradle.kts", "gradle.properties")
] + [os.path.join(ROOT, "app", "build.gradle.kts"), os.path.join(ROOT, "gradle", "libs.versions.toml")]:
    text = read(path)
    for pattern in FORBIDDEN:
        for m in re.finditer(pattern, text):
            line = text.count("\n", 0, m.start()) + 1
            problem("yarım", path, f"yasak ifade '{m.group(0)}' (satır {line})")

# ----------------------------------------------------------------------
# Ek: tree-sitter sözdizimi
# ----------------------------------------------------------------------
try:
    import tree_sitter_kotlin
    from tree_sitter import Language, Parser

    parser = Parser(Language(tree_sitter_kotlin.language()))

    def first_error(node):
        if node.type == "ERROR" or node.is_missing:
            return node
        for child in node.children:
            found = first_error(child)
            if found is not None:
                return found
        return None

    for path in kt_files:
        tree = parser.parse(read(path).encode("utf-8"))
        if tree.root_node.has_error:
            node = first_error(tree.root_node)
            where = f"satır {node.start_point[0] + 1}, sütun {node.start_point[1] + 1}" if node else "?"
            problem("sözdizimi", path, f"tree-sitter ayrıştırma hatası ({where})")
    syntax_checked = True
except ImportError:
    syntax_checked = False

# ----------------------------------------------------------------------
# Ek: strings() ve LocalAppColors üyeleri
# ----------------------------------------------------------------------
strings_src = read(os.path.join(SRC, *BASE_PACKAGE.split("."), "i18n", "AppStrings.kt"))
string_members = set(re.findall(r"\b(?:val|fun)\s+(\w+)", strings_src))
colors_src = read(os.path.join(SRC, *BASE_PACKAGE.split("."), "ui", "theme", "Color.kt"))
data_class_block = colors_src[colors_src.index("data class AppColors("):colors_src.index("val LightAppColors")]
color_members = set(re.findall(r"val\s+(\w+)\s*:", data_class_block))
for block_name in ("LightAppColors", "DarkAppColors"):
    block = colors_src[colors_src.index(f"val {block_name} = AppColors("):]
    block = block[:block.index("\n)\n") + 2]
    provided = set(re.findall(r"^\s+(\w+)\s*=", block, re.M))
    missing = color_members - provided
    if missing:
        problem("renk", os.path.join(SRC, "Color.kt"), f"{block_name} eksik alanlar: {sorted(missing)}")

for path in kt_files:
    code, clean, _ = file_info[path]
    if re.search(r"\bval\s+s\s*=\s*strings\(\)", clean):
        for member in set(re.findall(r"(?<![\w.])s\.(\w+)", clean)):
            if member not in string_members:
                problem("metin", path, f"AppStrings içinde olmayan üye: s.{member}")
    if re.search(r"\bval\s+colors\s*=\s*LocalAppColors\.current", clean):
        for member in set(re.findall(r"(?<![\w.])colors\.(\w+)", clean)):
            if member not in color_members and member not in ("copy",):
                problem("renk", path, f"AppColors içinde olmayan üye: colors.{member}")

# ----------------------------------------------------------------------
# Ek: proje içi çağrılarda isimli parametreler
# ----------------------------------------------------------------------
for path in kt_files:
    code, clean, package = file_info[path]
    file_imports = dict(
        (alias or full.split(".")[-1], full) for full, alias in re.findall(r"^import\s+([\w.]+)(?:\s+as\s+(\w+))?", code, re.M)
    )
    file_local = set(re.findall(r"\b(?:fun|class)\s+(?:<[^>]*>\s*)?(\w+)\s*\(", clean))
    for name, overloads in signatures.items():
        if name[0].islower() and name not in ("runBusy",):
            # yalnızca Composable/sınıf gibi büyük harfli çağrılar ve birkaç proje fonksiyonu
            continue
        imported_from = file_imports.get(name)
        resolves_to_project = (
            (imported_from is not None and imported_from.startswith(BASE_PACKAGE))
            or (imported_from is None and (name in declarations.get(package, set()) or name in file_local))
        )
        if not resolves_to_project:
            continue
        for m in re.finditer(r"(?<![\w.])" + name + r"\s*\(", clean):
            before = clean[max(0, m.start() - 20):m.start()]
            if re.search(r"\b(fun|class)\s+$", before):
                continue
            _, end = extract_params(clean, m.end() - 1)
            inner = clean[m.end():end]
            level = 0
            named = []
            token = ""
            for ch in inner:
                if ch in "([{":
                    level += 1
                elif ch in ")]}":
                    level -= 1
                if ch == "," and level == 0:
                    named.append(token)
                    token = ""
                else:
                    token += ch
            named.append(token)
            arg_names = {re.match(r"\s*(\w+)\s*=(?!=)", t).group(1) for t in named if re.match(r"\s*(\w+)\s*=(?!=)", t)}
            if not arg_names:
                continue
            if not any(arg_names <= params for params in overloads):
                best = min(overloads, key=lambda p: len(arg_names - p))
                problem("parametre", path, f"{name}(...) çağrısında bilinmeyen isimli parametre(ler): {sorted(arg_names - best)}")

# ----------------------------------------------------------------------
# Ek: veri setleri
# ----------------------------------------------------------------------
seed_dir = os.path.join(SRC, *BASE_PACKAGE.split("."), "data", "seed")
departments = re.findall(r'Department\("([^"]+)",\s*"([^"]+)"\)', read(os.path.join(seed_dir, "YeditepeDepartments.kt")))
club_ids = re.findall(r'SeedClub\(\s*id = "([a-z0-9_]+)"', read(os.path.join(seed_dir, "SeedClubs.kt")))
rules_text = read(os.path.join(ROOT, "firestore.rules"))
rules_ids = re.findall(r"'([a-z0-9_]+)'", rules_text[rules_text.index("function clubIds()"):rules_text.index("function legacyClubMap")])
rules_legacy = re.findall(r"'([a-z0-9_]+)': '([a-z0-9_]+)'", rules_text[rules_text.index("function legacyClubMap"):rules_text.index("function studentFieldsMatch")])
legacy_pairs = re.findall(r'"([a-z0-9_]+)" to "([a-z0-9_]+)"', read(os.path.join(seed_dir, "LegacyClubIds.kt")))
events_src = read(os.path.join(seed_dir, "SeedEvents.kt"))
calendar_rows = re.findall(r'Row\("(\d{4}-\d{2}-\d{2})", "(\d{2}:\d{2})", "(\d{2}:\d{2})", "([^"]+)", "([a-z0-9_]+)"', events_src)
demo_rows = re.findall(r'"(demo_\d{2})", "([a-z0-9_]+)"', events_src)
demo_clubs = re.findall(r'managedClubId = "([a-z0-9_]+)"', read(os.path.join(seed_dir, "DemoAccounts.kt")))
club_names = re.findall(r'SeedClub\(\s*id = "[a-z0-9_]+",\s*nameTr = "([^"]+)",\s*nameEn = "([^"]+)"', read(os.path.join(seed_dir, "SeedClubs.kt")))

EXPECTED_CLUBS = 57
if len(departments) != 71:
    problem("veri", seed_dir, f"bölüm sayısı 71 değil: {len(departments)}")
if len(club_ids) != EXPECTED_CLUBS or len(set(club_ids)) != EXPECTED_CLUBS:
    problem("veri", seed_dir, f"kulüp sayısı {EXPECTED_CLUBS} değil/tekrarlı: {len(club_ids)}")
if len(club_names) != len(club_ids):
    problem("veri", seed_dir, f"SeedClub ad alanları okunamadı ({len(club_names)}/{len(club_ids)})")
for name_tr, name_en in club_names:
    if "(" in name_tr or "(" in name_en:
        problem("veri", seed_dir, f"kulüp adında parantez/karışık dil: {name_tr} / {name_en}")
if set(rules_ids) != set(club_ids):
    problem("veri", os.path.join(ROOT, "firestore.rules"), "firestore.rules clubIds() SeedClubs ile aynı değil")
for row in calendar_rows:
    if row[4] not in club_ids:
        problem("veri", seed_dir, f"takvim etkinliği bilinmeyen kulübe bağlı: {row[3]} -> {row[4]}")
for demo_id, club_id in demo_rows:
    if club_id not in club_ids:
        problem("veri", seed_dir, f"demo etkinlik bilinmeyen kulübe bağlı: {demo_id} -> {club_id}")
for club_id in demo_clubs:
    if club_id not in club_ids:
        problem("veri", seed_dir, f"DemoAccounts.managedClubId bilinmeyen kulüp: {club_id}")
if not demo_clubs:
    problem("veri", seed_dir, "DemoAccounts içinde managedClubId bulunamadı")

# Kullanıcının verdiği 57 kulüplük Türkçe liste birebir ve aynı sırada olmalı.
EXPECTED_TR = [
    "Bilişim Kulübü", "IEEE Yeditepe Öğrenci Kolu", "Mühendislik Kulübü", "Yapay Zeka ve Veri Bilimi Kulübü",
    "Oyun Geliştirme ve E-Spor Kulübü", "Genetik ve Biyomühendislik Kulübü", "Havacılık ve Uzay Kulübü",
    "Bilim Kurgu ve Fantastik Kurgu Kulübü", "İşletme Kulübü", "Ekonomi Kulübü", "Girişimcilik Kulübü",
    "Finans ve Yatırım Kulübü", "Lojistik Kulübü", "Uluslararası Ticaret ve İşletmecilik Kulübü",
    "Siyaset Bilimi ve Uluslararası İlişkiler Kulübü", "Hukuk Kulübü", "Model Birleşmiş Milletler Kulübü",
    "Münazara Kulübü", "Tiyatro Kulübü", "Müzik Kulübü", "Dans Kulübü", "Halk Dansları ve Folklor Kulübü",
    "Fotoğrafçılık Kulübü", "Sinema Kulübü", "Güzel Sanatlar Kulübü", "Mimarlık ve Tasarım Kulübü",
    "Moda ve Tekstil Tasarımı Kulübü", "Edebiyat Kulübü", "İletişim Kulübü", "Halkla İlişkiler ve Tanıtım Kulübü",
    "Gastronomi ve Mutfak Sanatları Kulübü", "Tıp Öğrencileri Birliği", "Diş Hekimliği Kulübü", "Eczacılık Kulübü",
    "Beslenme ve Diyetetik Kulübü", "Fizyoterapi ve Rehabilitasyon Kulübü", "Hemşirelik Kulübü", "Psikoloji Kulübü",
    "Atatürkçü Düşünce Kulübü", "Sosyal Destek ve Dayanışma Kulübü", "Hayvan Hakları ve Doğayı Koruma Kulübü",
    "Çevre ve Sürdürülebilirlik Kulübü", "Genç Kızılay Kulübü", "LÖSEV Fayda Kulübü", "Toplum Gönüllüleri Kulübü",
    "Felsefe Kulübü", "Tarih Kulübü", "Sosyoloji ve Antropoloji Kulübü", "Erasmus Öğrenci Ağı",
    "Doğa Sporları Kulübü", "Yelken ve Denizcilik Kulübü", "Sualtı Sporları Kulübü", "Kayak ve Snowboard Kulübü",
    "Tenis Kulübü", "Motor Sporları ve Otomotiv Kulübü", "Satranç Kulübü", "Kültür ve Gezi Kulübü",
]
if [name_tr for name_tr, _ in club_names] != EXPECTED_TR:
    problem("veri", seed_dir, "SeedClubs Türkçe adları verilen 57 kulüplük listeyle birebir aynı değil")

# Eski (v1) kimlik eşlemesi: Kotlin ve kurallar aynı, hedefler güncel listede, anahtarlar güncel listede değil.
if sorted(legacy_pairs) != sorted(rules_legacy):
    problem("veri", os.path.join(ROOT, "firestore.rules"), "legacyClubMap() LegacyClubIds.kt ile aynı değil")
for old_id, new_id in legacy_pairs:
    if new_id not in club_ids:
        problem("veri", seed_dir, f"LegacyClubIds hedefi güncel listede yok: {old_id} -> {new_id}")
    if old_id in club_ids:
        problem("veri", seed_dir, f"LegacyClubIds anahtarı zaten güncel bir kimlik: {old_id}")

# Enum'lar üzerinde `when` ifadelerinin eksiksiz olması (derleyici gibi): AppStrings'teki dallar.
strings_src = read(os.path.join(SRC, *BASE_PACKAGE.split("."), "i18n", "AppStrings.kt"))
for enum_name, enum_file in (("FieldError", "Validators.kt"), ("AppError", "AppError.kt")):
    enum_src = read(os.path.join(SRC, *BASE_PACKAGE.split("."), "util", enum_file))
    body = re.search(r"enum class " + enum_name + r"\s*\{([^}]*)\}", enum_src)
    values = [v.strip() for v in body.group(1).split(",") if v.strip()] if body else []
    for value in values:
        if f"{enum_name}.{value} ->" not in strings_src:
            problem("when", os.path.join(SRC, *BASE_PACKAGE.split("."), "i18n", "AppStrings.kt"),
                    f"{enum_name}.{value} için metin dalı yok (when eksik)")

# ----------------------------------------------------------------------
# Rapor
# ----------------------------------------------------------------------
print(f"Taranan: {len(kt_files)} .kt, {len(xml_files)} .xml dosyası")
print(f"Sözdizimi (tree-sitter-kotlin): {'kontrol edildi' if syntax_checked else 'ATLANDI (pip install tree-sitter tree-sitter-kotlin)'}")
print(f"Veri: {len(departments)} bölüm, {len(club_ids)} kulüp, "
      f"{len(calendar_rows)} takvim + {len(demo_rows)} demo etkinlik, kurallarda {len(set(rules_ids))} kulüp kimliği, "
      f"{len(legacy_pairs)} eski kimlik eşlemesi")
if problems:
    print(f"\n{len(problems)} sorun bulundu:")
    for kind, path, message in problems:
        print(f"  [{kind}] {path}: {message}")
    sys.exit(1)
print("\nSorun bulunmadı.")
