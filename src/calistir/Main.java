package calistir;

import okul.Uygulama;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        // IDE ve dosyaya yönlendirilen çıktılarda Windows kod sayfasına bağlı kalma.
        if (System.console() == null) {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        }
        new Uygulama().baslat();
    }
}
