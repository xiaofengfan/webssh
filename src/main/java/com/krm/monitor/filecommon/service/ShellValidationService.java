package com.krm.monitor.filecommon.service;

import java.util.List;
import java.util.Map;

public interface ShellValidationService {

    Map<String, Object> validateSyntax(String script);

    List<String> checkCommonErrors(String script);

    boolean hasShebang(String script);

    List<String> extractCommands(String script);

    Map<String, String> analyzeVariables(String script);

    boolean hasUnclosedQuotes(String script);

    boolean hasUnclosedBrackets(String script);

    String getScriptInfo(String script);
}