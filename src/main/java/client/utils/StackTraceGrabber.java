package client.utils;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * @author 豆包
 */
public class StackTraceGrabber {
    public static String grab(Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        throwable.printStackTrace(printWriter);
        return stringWriter.toString();
    }
}