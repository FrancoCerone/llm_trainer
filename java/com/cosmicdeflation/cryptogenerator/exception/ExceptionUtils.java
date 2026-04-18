package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;

@Component
public class ExceptionUtils {

    public String getStackTraceAsString(Exception e) {
        StringWriter stringWriter = new StringWriter();
        try (PrintWriter printWriter = new PrintWriter(stringWriter)) {
            e.printStackTrace(printWriter);
        }
        return stringWriter.toString();
    }

    public String getExceptionMessagesWithCauses(Throwable throwable) {
        if (throwable == null) {
            return "";
        }
        StringBuilder messages = new StringBuilder();
        Throwable current = throwable;
        
        while (current != null) {
            if (current.getMessage() != null) {
                if (!messages.isEmpty()) {
                    messages.append("\n  -> Caused by: ");
                }
                messages.append(current.getMessage());
            }
            current = current.getCause();
        }
        return messages.toString();
    }

}
