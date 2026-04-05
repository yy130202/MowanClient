package client.utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;

public class QQ {

    public static List<String> qq() {
        LinkedList<String> result = new LinkedList<>();

        Path old = Paths.get(System.getProperty("user.home"), "Documents", "Tencent Files");
        if (Files.exists(old)) {
            if (Files.isDirectory(old)) {
                try (var list = Files.list(old)) {
                    list.forEach(path -> result.add(path.getFileName().toString()));
                } catch (Exception e) {
                }
            }
        }

        Path nt = Paths.get(System.getProperty("user.home"), "Documents", "Tencent Files", "nt_qq", "global", "nt_data", "Login");
        if (Files.exists(nt)) {
            if (Files.isDirectory(nt)) {
                try (var list = Files.list(nt)) {
                    list.forEach(path -> result.add(path.getFileName().toString().replace(".", "")));
                } catch (Exception e) {
                }
            }
        }

        return result;
    }
}
