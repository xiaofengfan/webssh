package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.service.ShellValidationService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ShellValidationServiceImpl implements ShellValidationService {

    private static final Pattern SHEBANG_PATTERN = Pattern.compile("^#!.*$", Pattern.MULTILINE);
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\$\\{?([a-zA-Z_][a-zA-Z0-9_]*)\\}?");
    private static final Pattern COMMAND_PATTERN = Pattern.compile("(?m)^\\s*([a-zA-Z][a-zA-Z0-9_/-]*)(?:\\s|$)");
    private static final Pattern SINGLE_QUOTE_PATTERN = Pattern.compile("'(?:[^'\\\\]|\\\\.)*'");
    private static final Pattern DOUBLE_QUOTE_PATTERN = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"");
    private static final Pattern BACKTICK_PATTERN = Pattern.compile("`(?:[^`\\\\]|\\\\.)*`");
    private static final Pattern IF_PATTERN = Pattern.compile("\\bif\\s+");
    private static final Pattern THEN_PATTERN = Pattern.compile("\\bthen\\b");
    private static final Pattern FI_PATTERN = Pattern.compile("\\bfi\\b");
    private static final Pattern FOR_PATTERN = Pattern.compile("\\bfor\\s+");
    private static final Pattern DO_PATTERN = Pattern.compile("\\bdo\\b");
    private static final Pattern DONE_PATTERN = Pattern.compile("\\bdone\\b");
    private static final Pattern WHILE_PATTERN = Pattern.compile("\\bwhile\\s+");
    private static final Pattern CASE_PATTERN = Pattern.compile("\\bcase\\s+");
    private static final Pattern ESAC_PATTERN = Pattern.compile("\\besac\\b");
    private static final Pattern FUNCTION_PATTERN = Pattern.compile("\\bfuction\\s+([a-zA-Z_][a-zA-Z0-9_]*)");
    private static final Pattern FUNCTION_ALT_PATTERN = Pattern.compile("()([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\(\\)");
    private static final Pattern SUBSTITUTION_PATTERN = Pattern.compile("\\$\\((?:[^()]|\\([^()]*\\))*\\)");
    private static final Pattern ARITHMETIC_PATTERN = Pattern.compile("^\\$\\((.+)\\)$|^\\(\\(.*\\)\\)$|^\\[\\[.*\\]\\]$");

    private static final Set<String> DANGEROUS_COMMANDS = new HashSet<>(Arrays.asList(
        "rm -rf /", "mkfs", "dd if=", ":(){:|:&};:", "> /dev/sda",
        "chmod -R 777 /", "wget .* | sh", "curl .* | sh"
    ));

    private static final Map<String, String> COMMON_COMMAND_HELP = new HashMap<>();

    static {
        COMMON_COMMAND_HELP.put("echo", "输出文本到标准输出");
        COMMON_COMMAND_HELP.put("cat", "连接并显示文件内容");
        COMMON_COMMAND_HELP.put("grep", "文本搜索工具");
        COMMON_COMMAND_HELP.put("awk", "文本处理和数据提取");
        COMMON_COMMAND_HELP.put("sed", "流编辑器用于文本转换");
        COMMON_COMMAND_HELP.put("cut", "剪切文件列");
        COMMON_COMMAND_HELP.put("sort", "排序文本行");
        COMMON_COMMAND_HELP.put("uniq", "报告或省略重复行");
        COMMON_COMMAND_HELP.put("wc", "打印文件行数、字数、字节数");
        COMMON_COMMAND_HELP.put("head", "输出文件开头部分");
        COMMON_COMMAND_HELP.put("tail", "输出文件结尾部分");
        COMMON_COMMAND_HELP.put("find", "在目录结构中搜索文件");
        COMMON_COMMAND_HELP.put("xargs", "从标准输入构建和执行命令");
        COMMON_COMMAND_HELP.put("curl", "从服务器传输数据");
        COMMON_COMMAND_HELP.put("wget", "非交互式网络下载工具");
        COMMON_COMMAND_HELP.put("tar", "归档工具");
        COMMON_COMMAND_HELP.put("gzip", "文件压缩工具");
        COMMON_COMMAND_HELP.put("ssh", "安全远程登录");
        COMMON_COMMAND_HELP.put("scp", "安全复制文件");
        COMMON_COMMAND_HELP.put("rsync", "远程文件同步工具");
        COMMON_COMMAND_HELP.put("docker", "容器管理工具");
        COMMON_COMMAND_HELP.put("kubectl", "Kubernetes命令行工具");
        COMMON_COMMAND_HELP.put("systemctl", "系统服务管理器");
        COMMON_COMMAND_HELP.put("service", "运行系统服务");
        COMMON_COMMAND_HELP.put("ps", "报告进程状态");
        COMMON_COMMAND_HELP.put("top", "显示实时进程");
        COMMON_COMMAND_HELP.put("kill", "终止进程");
        COMMON_COMMAND_HELP.put("netstat", "网络统计信息");
        COMMON_COMMAND_HELP.put("ss", "Socket统计信息");
        COMMON_COMMAND_HELP.put("iptables", "Linux防火墙");
        COMMON_COMMAND_HELP.put("chmod", "更改文件权限");
        COMMON_COMMAND_HELP.put("chown", "更改文件所有者");
        COMMON_COMMAND_HELP.put("useradd", "创建新用户");
        COMMON_COMMAND_HELP.put("passwd", "修改用户密码");
        COMMON_COMMAND_HELP.put("crontab", "计划任务管理");
        COMMON_COMMAND_HELP.put("df", "报告文件系统磁盘空间");
        COMMON_COMMAND_HELP.put("du", "估算文件空间使用");
        COMMON_COMMAND_HELP.put("mount", "挂载文件系统");
        COMMON_COMMAND_HELP.put("umount", "卸载文件系统");
        COMMON_COMMAND_HELP.put("ln", "创建链接");
        COMMON_COMMAND_HELP.put("cp", "复制文件和目录");
        COMMON_COMMAND_HELP.put("mv", "移动或重命名文件");
        COMMON_COMMAND_HELP.put("rm", "删除文件或目录");
        COMMON_COMMAND_HELP.put("mkdir", "创建目录");
        COMMON_COMMAND_HELP.put("touch", "修改文件时间或创建空文件");
        COMMON_COMMAND_HELP.put("cd", "更改当前目录");
        COMMON_COMMAND_HELP.put("pwd", "打印工作目录");
        COMMON_COMMAND_HELP.put("ls", "列出目录内容");
        COMMON_COMMAND_HELP.put("tree", "以树形结构显示目录");
    }

    @Override
    public Map<String, Object> validateSyntax(String script) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        Map<String, Object> structure = new LinkedHashMap<>();

        if (script == null || script.trim().isEmpty()) {
            errors.add("脚本内容不能为空");
            result.put("valid", false);
            result.put("errors", errors);
            return result;
        }

        if (!hasShebang(script)) {
            warnings.add("建议在脚本开头添加Shebang行，如: #!/bin/bash");
            structure.put("hasShebang", false);
        } else {
            structure.put("hasShebang", true);
            String shebang = getShebangLine(script);
            structure.put("shebang", shebang);
        }

        if (hasUnclosedQuotes(script)) {
            errors.add("检测到未闭合的引号，可能导致语法错误");
        }

        if (hasUnclosedBrackets(script)) {
            errors.add("检测到未闭合的括号");
        }

        List<String> commonErrors = checkCommonErrors(script);
        errors.addAll(commonErrors);

        Map<String, Integer> controlStructures = analyzeControlStructures(script);
        structure.put("controlStructures", controlStructures);

        boolean controlFlowOk = validateControlFlow(script, controlStructures, errors);
        if (!controlFlowOk) {
            errors.add("检测到控制结构不匹配");
        }

        List<String> extractedCommands = extractCommands(script);
        structure.put("commands", extractedCommands);
        structure.put("commandCount", extractedCommands.size());

        Map<String, String> variables = analyzeVariables(script);
        structure.put("variables", variables);
        structure.put("variableCount", variables.size());

        List<String> dangerousPatterns = checkDangerousPatterns(script);
        if (!dangerousPatterns.isEmpty()) {
            warnings.add("检测到可能危险的命令模式: " + String.join(", ", dangerousPatterns));
        }

        List<String> improvements = getImprovementSuggestions(script, extractedCommands);
        suggestions.addAll(improvements);

        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("warnings", warnings);
        result.put("suggestions", suggestions);
        result.put("structure", structure);
        result.put("lineCount", script.split("\n").length);
        result.put("characterCount", script.length());

        return result;
    }

    @Override
    public List<String> checkCommonErrors(String script) {
        List<String> errors = new ArrayList<>();
        String[] lines = script.split("\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int lineNum = i + 1;

            if (line.trim().startsWith("#")) {
                continue;
            }

            if (line.matches(".*\\$\\{\\s+.*")) {
                errors.add("第 " + lineNum + " 行: 变量引用格式错误，${ 和变量名之间不应有空格");
            }

            if (line.matches(".*\\bif\\s+.*\\bthen\\b.*") && !line.contains(";")) {
            }

            if (line.matches(".*\\[\\s+.*\\b-eq\\b.*\\b=\\b.*") ||
                line.matches(".*\\[\\s+.*\\b==\\b.*")) {
                errors.add("第 " + lineNum + " 行: 在 [ ] 条件判断中应使用 = 或 == 进行字符串比较");
            }

            if (line.matches(".*\\btest\\s+.*\\b-eq\\b.*\\b=\\b.*")) {
                errors.add("第 " + lineNum + " 行: test 命令中 -eq 用于数值比较，= 用于字符串比较");
            }

            if (line.matches(".*[^\\\\];\\s*$") && !line.trim().startsWith("if") &&
                !line.trim().startsWith("for") && !line.trim().startsWith("while") &&
                !line.trim().contains("then") && !line.trim().contains("do")) {
            }

            if (line.matches(".*\\bfor\\s+\\w+\\s+in\\s*;.*do.*") ||
                (line.matches(".*\\bfor\\s+\\w+\\s+in\\s+\\S+.*") && script.contains("do"))) {
            }

            if (line.matches("\\s*while\\s+\\[\\s+\\[.*")) {
                errors.add("第 " + lineNum + " 行: 不应在 while 后面使用双中括号 [[ ，应使用单中括号 [ 或 (( ");
            }

            if (line.matches(".*\\|\\s*&\\s*.*")) {
                errors.add("第 " + lineNum + " 行: 管道符后不应紧跟 & ，请检查命令语法");
            }

            if (line.matches(".*\\&\\s*\\|\\s*.*")) {
                errors.add("第 " + lineNum + " 行: & 与 | 不应连续使用，请检查命令语法");
            }

            if (line.matches(".*\\bfor\\s+in\\s+.*\\bin\\b.*")) {
                errors.add("第 " + lineNum + " 行: for...in 循环中不应再包含 in 关键字");
            }

            Pattern varAssign = Pattern.compile("^\\s*([a-zA-Z_][a-zA-Z0-9_]*)=.*");
            Matcher varMatcher = varAssign.matcher(line);
            if (varMatcher.find() && line.contains("=") && !line.matches(".*\\bexport\\s+.*")) {
                String varName = varMatcher.group(1);
                if (varName.equals("if") || varName.equals("then") || varName.equals("else") ||
                    varName.equals("fi") || varName.equals("for") || varName.equals("do") ||
                    varName.equals("done") || varName.equals("while") || varName.equals("case") ||
                    varName.equals("esac") || varName.equals("function")) {
                    errors.add("第 " + lineNum + " 行: 不能使用Shell保留字作为变量名: " + varName);
                }
            }

            if (line.matches(".*\\bsource\\s+.*") || line.matches(".*\\b\\.\\s+.*")) {
            }
        }

        int ifCount = 0, thenCount = 0, fiCount = 0;
        int forCount = 0, doCount = 0, doneCount = 0;
        int whileCount = 0;
        int caseCount = 0, esacCount = 0;

        for (String ln : lines) {
            String trimmed = ln.trim();
            if (trimmed.startsWith("#")) continue;

            if (trimmed.matches("^\\s*if\\b.*")) ifCount++;
            if (trimmed.matches(".*\\bthen\\b.*") && !trimmed.matches(".*\\bif\\b.*then.*")) thenCount++;
            if (trimmed.matches("^\\s*fi\\b.*")) fiCount++;
            if (trimmed.matches("^\\s*for\\b.*")) forCount++;
            if (trimmed.matches(".*\\bdo\\b.*") && !trimmed.matches(".*\\bdone\\b.*")) doCount++;
            if (trimmed.matches("^\\s*done\\b.*")) doneCount++;
            if (trimmed.matches("^\\s*while\\b.*")) whileCount++;
            if (trimmed.matches("^\\s*case\\b.*")) caseCount++;
            if (trimmed.matches("^\\s*esac\\b.*")) esacCount++;
        }

        if (ifCount > 0 && ifCount != fiCount) {
            errors.add("if/fi 语句不匹配: 有 " + ifCount + " 个 if，但有 " + fiCount + " 个 fi");
        }
        if (forCount > 0 && forCount != doneCount) {
            errors.add("for/done 语句不匹配: 有 " + forCount + " 个 for，但有 " + doneCount + " 个 done");
        }
        if (whileCount > 0 && whileCount != doneCount) {
            errors.add("while/done 语句不匹配: 有 " + whileCount + " 个 while，但有 " + doneCount + " 个 done");
        }
        if (caseCount > 0 && caseCount != esacCount) {
            errors.add("case/esac 语句不匹配: 有 " + caseCount + " 个 case，但有 " + esacCount + " 个 esac");
        }

        return errors;
    }

    @Override
    public boolean hasShebang(String script) {
        String firstLine = script.split("\n")[0];
        return firstLine.trim().startsWith("#!");
    }

    private String getShebangLine(String script) {
        String firstLine = script.split("\n")[0];
        if (firstLine.trim().startsWith("#!")) {
            return firstLine.trim();
        }
        return "";
    }

    @Override
    public List<String> extractCommands(String script) {
        Set<String> commands = new LinkedHashSet<>();
        String[] lines = script.split("\n");

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;

            String cleaned = removeComments(trimmed);
            cleaned = removeStrings(cleaned);

            String[] parts = cleaned.split("\\s+");
            for (String part : parts) {
                if (part.isEmpty()) continue;

                part = part.replaceAll("^[;|&`$(){}<>]+", "");
                if (part.isEmpty()) continue;

                if (part.contains("=") && !part.matches(".*[|&;<>].*")) {
                    continue;
                }

                if (commands.contains(part)) {
                    continue;
                }

                if (COMMON_COMMAND_HELP.containsKey(part)) {
                    commands.add(part);
                } else if (part.matches("^[a-zA-Z][a-zA-Z0-9_/.-]*$") && !part.matches(".*\\d+.*")) {
                    commands.add(part);
                }
            }
        }

        return new ArrayList<>(commands);
    }

    private String removeComments(String line) {
        int quoteCount = 0;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '\'' && !inDoubleQuote) {
                inSingleQuote = !inSingleQuote;
            } else if (c == '"' && !inSingleQuote) {
                inDoubleQuote = !inDoubleQuote;
            } else if (c == '#' && !inSingleQuote && !inDoubleQuote && (i == 0 || line.charAt(i-1) == ' ' || line.charAt(i-1) == '\t')) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private String removeStrings(String script) {
        script = script.replaceAll(SINGLE_QUOTE_PATTERN.pattern(), "''");
        script = script.replaceAll(DOUBLE_QUOTE_PATTERN.pattern(), "\"\"");
        script = script.replaceAll(BACKTICK_PATTERN.pattern(), "``");
        return script;
    }

    @Override
    public Map<String, String> analyzeVariables(String script) {
        Map<String, String> variables = new LinkedHashMap<>();
        String cleaned = removeStrings(script);

        Matcher matcher = VARIABLE_PATTERN.matcher(cleaned);
        Set<String> found = new LinkedHashSet<>();
        while (matcher.find()) {
            String varName = matcher.group(1);
            if (!found.contains(varName)) {
                found.add(varName);
                String description = getVariableDescription(varName);
                variables.put(varName, description);
            }
        }

        return variables;
    }

    private String getVariableDescription(String varName) {
        Map<String, String> commonVars = new HashMap<>();
        commonVars.put("PATH", "系统路径环境变量");
        commonVars.put("HOME", "用户主目录");
        commonVars.put("USER", "当前用户名");
        commonVars.put("SHELL", "用户登录Shell");
        commonVars.put("PWD", "当前工作目录");
        commonVars.put("HOSTNAME", "主机名");
        commonVars.put("LANG", "语言环境");
        commonVars.put("PS1", "命令行提示符");
        commonVars.put("TERM", "终端类型");

        if (commonVars.containsKey(varName)) {
            return commonVars.get(varName);
        }

        if (varName.matches(".*[Uu]ser.*")) return "用户名相关变量";
        if (varName.matches(".*[Pp]ass.*")) return "密码相关变量(注意敏感信息)";
        if (varName.matches(".*[Dd]ir.*")) return "目录路径变量";
        if (varName.matches(".*[Ff]ile.*")) return "文件路径变量";
        if (varName.matches(".*[Hh]ost.*")) return "主机相关变量";
        if (varName.matches(".*[Pp]ort.*")) return "端口相关变量";
        if (varName.matches(".*[Ii]p.*")) return "IP地址变量";
        if (varName.matches(".*[Ee]nv.*")) return "环境变量";
        if (varName.matches(".*[Ll]og.*")) return "日志相关变量";
        if (varName.matches(".*[Cc]onfig.*")) return "配置相关变量";
        if (varName.matches(".*[Tt]emp.*")) return "临时文件变量";

        return "用户自定义变量";
    }

    @Override
    public boolean hasUnclosedQuotes(String script) {
        int singleQuotes = 0;
        int doubleQuotes = 0;
        boolean inComment = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);

            if (c == '\n') {
                inComment = false;
                continue;
            }
            if (c == '#' && !inComment) {
                inComment = true;
                continue;
            }
            if (inComment) continue;

            if (c == '\\' && i + 1 < script.length()) {
                i++;
                continue;
            }

            if (c == '\'') {
                singleQuotes++;
            } else if (c == '"') {
                doubleQuotes++;
            }
        }

        return singleQuotes % 2 != 0 || doubleQuotes % 2 != 0;
    }

    @Override
    public boolean hasUnclosedBrackets(String script) {
        int round = 0;
        int square = 0;
        int curly = 0;
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inComment = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);

            if (c == '\n') {
                inComment = false;
                continue;
            }
            if (c == '#' && !inSingleQuote && !inDoubleQuote) {
                inComment = true;
                continue;
            }
            if (inComment) continue;

            if (c == '\\' && i + 1 < script.length()) {
                i++;
                continue;
            }

            if (c == '\'' && !inDoubleQuote) {
                inSingleQuote = !inSingleQuote;
                continue;
            }
            if (c == '"' && !inSingleQuote) {
                inDoubleQuote = !inDoubleQuote;
                continue;
            }

            if (!inSingleQuote && !inDoubleQuote) {
                switch (c) {
                    case '(': round++; break;
                    case ')': round--; break;
                    case '[': square++; break;
                    case ']': square--; break;
                    case '{': curly++; break;
                    case '}': curly--; break;
                }
            }
        }

        return round != 0 || square != 0 || curly != 0;
    }

    private Map<String, Integer> analyzeControlStructures(String script) {
        Map<String, Integer> structures = new LinkedHashMap<>();
        String[] lines = script.split("\n");

        int ifCount = 0, thenCount = 0, elseCount = 0, elifCount = 0, fiCount = 0;
        int forCount = 0, doCount = 0, doneCount = 0;
        int whileCount = 0;
        int caseCount = 0, esacCount = 0;
        int functionCount = 0;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("#")) continue;

            if (trimmed.matches("^\\s*if\\b.*")) ifCount++;
            if (trimmed.matches(".*\\bthen\\b.*")) thenCount++;
            if (trimmed.matches(".*\\belse\\b.*") && !trimmed.contains("elif")) elseCount++;
            if (trimmed.matches(".*\\belif\\b.*")) elifCount++;
            if (trimmed.matches("^\\s*fi\\b.*")) fiCount++;
            if (trimmed.matches("^\\s*for\\b.*")) forCount++;
            if (trimmed.matches(".*\\bdo\\b.*") && !trimmed.matches(".*\\bdone\\b.*")) doCount++;
            if (trimmed.matches("^\\s*done\\b.*")) doneCount++;
            if (trimmed.matches("^\\s*while\\b.*")) whileCount++;
            if (trimmed.matches("^\\s*case\\b.*")) caseCount++;
            if (trimmed.matches("^\\s*esac\\b.*")) esacCount++;
            if (trimmed.matches("^\\s*function\\s+.*") || trimmed.matches("^\\s*\\w+\\s*\\(\\)\\s*\\{.*")) {
                functionCount++;
            }
        }

        structures.put("if", ifCount);
        structures.put("then", thenCount);
        structures.put("else", elseCount);
        structures.put("elif", elifCount);
        structures.put("fi", fiCount);
        structures.put("for", forCount);
        structures.put("do", doCount);
        structures.put("done", doneCount);
        structures.put("while", whileCount);
        structures.put("case", caseCount);
        structures.put("esac", esacCount);
        structures.put("function", functionCount);

        return structures;
    }

    private boolean validateControlFlow(String script, Map<String, Integer> structures, List<String> errors) {
        int ifCount = structures.getOrDefault("if", 0);
        int fiCount = structures.getOrDefault("fi", 0);
        int forCount = structures.getOrDefault("for", 0);
        int doneCount = structures.getOrDefault("done", 0);
        int whileCount = structures.getOrDefault("while", 0);
        int caseCount = structures.getOrDefault("case", 0);
        int esacCount = structures.getOrDefault("esac", 0);

        if (ifCount > 0 && ifCount != fiCount) {
            return false;
        }
        if ((forCount > 0 || whileCount > 0) && (forCount + whileCount) != doneCount) {
            return false;
        }
        if (caseCount > 0 && caseCount != esacCount) {
            return false;
        }

        return true;
    }

    private List<String> checkDangerousPatterns(String script) {
        List<String> found = new ArrayList<>();
        for (String pattern : DANGEROUS_COMMANDS) {
            if (script.toLowerCase().contains(pattern.toLowerCase())) {
                found.add(pattern);
            }
        }
        return found;
    }

    private List<String> getImprovementSuggestions(String script, List<String> commands) {
        List<String> suggestions = new ArrayList<>();

        if (!script.contains("set -e") && !script.contains("set -u") && !script.contains("set -o pipefail")) {
            suggestions.add("建议在脚本开头添加 set -e（遇到错误立即退出）或 set -u（使用未定义变量时报错）以提高脚本安全性");
        }

        if (script.contains("rm -rf") && !script.contains("set -e")) {
            suggestions.add("检测到 rm -rf 命令，建议配合 set -e 使用以防止意外删除");
        }

        if (script.contains("chmod 777") || script.contains("chmod -R 777")) {
            suggestions.add("检测到 chmod 777 命令，这可能存在安全风险，建议使用更严格的权限设置");
        }

        if (script.contains("eval") || script.contains("exec")) {
            suggestions.add("检测到 eval 或 exec 命令，这些命令可能存在安全风险，请谨慎使用");
        }

        for (String cmd : commands) {
            if (COMMON_COMMAND_HELP.containsKey(cmd)) {
            }
        }

        if (!script.contains("echo") && !script.contains("printf") && commands.size() > 3) {
            suggestions.add("建议在关键步骤添加 echo 或 printf 输出，以便追踪脚本执行进度");
        }

        if (script.contains("cd ") && !script.contains("cd \"$") && script.contains("cd $")) {
            suggestions.add("cd 命令中使用了变量，建议使用 cd \"$VAR\" 或 cd \"${VAR}\" 防止目录名包含空格导致错误");
        }

        long lineCount = script.split("\n").length;
        if (lineCount > 100 && !script.contains("LOG_FILE") && !script.contains("log_file")) {
            suggestions.add("脚本较长，建议添加日志记录功能");
        }

        return suggestions;
    }

    @Override
    public String getScriptInfo(String script) {
        if (script == null || script.trim().isEmpty()) {
            return "空脚本";
        }

        StringBuilder info = new StringBuilder();
        info.append("脚本长度: ").append(script.split("\n").length).append(" 行\n");
        info.append("字符数: ").append(script.length()).append("\n");

        if (hasShebang(script)) {
            info.append("Shebang: ").append(getShebangLine(script)).append("\n");
        }

        List<String> commands = extractCommands(script);
        info.append("包含 ").append(commands.size()).append(" 个命令\n");

        Map<String, Integer> structures = analyzeControlStructures(script);
        int totalStructures = structures.values().stream().mapToInt(Integer::intValue).sum();
        if (totalStructures > 0) {
            info.append("包含控制结构: ");
            structures.forEach((k, v) -> {
                if (v > 0) info.append(k).append("(").append(v).append(") ");
            });
            info.append("\n");
        }

        return info.toString();
    }
}