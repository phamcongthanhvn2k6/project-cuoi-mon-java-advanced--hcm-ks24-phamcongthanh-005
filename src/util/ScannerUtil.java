package util;

import java.io.Console;
import java.util.Scanner;

public class ScannerUtil {
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Đọc chuỗi văn bản từ bàn phím, không cho phép để trống.
     * @param prompt Câu nhắc người dùng
     * @return Chuỗi đã nhập (đã trim)
     */
    public static String readString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("❌ Lỗi: Dữ liệu không được để trống. Vui lòng nhập lại!");
            }
        } while (input.isEmpty());
        return input;
    }

    /**
     * Đọc chuỗi văn bản từ bàn phím, cho phép để trống (nhấn Enter để bỏ qua).
     * @param prompt Câu nhắc người dùng
     * @return Chuỗi đã nhập hoặc chuỗi trống nếu người dùng nhấn Enter
     */
    public static String readOptionalString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Đọc mật khẩu từ bàn phím. Sử dụng Console để ẩn ký tự (*) nếu chạy trên Terminal thực tế.
     * Nếu chạy trong IDE (không có Console), sẽ quay lại hiển thị văn bản bình thường.
     * @param prompt Câu nhắc
     * @return Mật khẩu đã nhập
     */
    public static String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] passwordArray = console.readPassword(prompt);
            return new String(passwordArray);
        } else {
            // Fallback dành cho IDE console (như Eclipse, IntelliJ, NetBeans)
            return readString(prompt);
        }
    }

    /**
     * Đọc số nguyên kèm theo giá trị tối thiểu.
     * @param prompt Câu nhắc
     * @param min Giá trị tối thiểu
     * @return Số nguyên >= min
     */
    public static int readInt(String prompt, int min) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min) {
                return value;
            }
            System.out.println("❌ Lỗi: Giá trị phải từ " + min + " trở lên!");
        }
    }

    /**
     * Đọc số nguyên trong khoảng [min, max].
     * @param prompt Câu nhắc
     * @param min Giá trị tối thiểu
     * @param max Giá trị tối đa
     * @return Số nguyên hợp lệ trong khoảng
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("❌ Lỗi: Vui lòng nhập trong khoảng từ " + min + " đến " + max + "!");
        }
    }

    /**
     * Đọc số nguyên an toàn, xử lý ngoại lệ nếu người dùng nhập chữ.
     * @param prompt Câu nhắc
     * @return Số nguyên hợp lệ
     */
    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("❌ Lỗi: Vui lòng nhập một số nguyên hợp lệ!");
            }
        }
    }

    /**
     * Đọc số thực kèm theo giá trị tối thiểu.
     * @param prompt Câu nhắc
     * @param min Giá trị tối thiểu
     * @return Số thực >= min
     */
    public static double readDouble(String prompt, double min) {
        while (true) {
            double value = readDouble(prompt);
            if (value >= min) {
                return value;
            }
            System.out.println("❌ Lỗi: Giá trị phải từ " + min + " trở lên!");
        }
    }

    /**
     * Đọc số thực an toàn (dùng cho tiền tệ hoặc giá cả).
     * @param prompt Câu nhắc
     * @return Số thực hợp lệ
     */
    public static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("❌ Lỗi: Vui lòng nhập một số hợp lệ!");
            }
        }
    }
}
