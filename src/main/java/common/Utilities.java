package common;

import java.util.Random;

public class Utilities {

    /**
     * Trả về đường dẫn gốc của project.
     */
    public static String getProjectPath() {
        return System.getProperty("user.dir");
    }

    /**
     * Sinh chuỗi ngẫu nhiên gồm chữ thường + số, độ dài tùy chọn.
     */
    public static String generateRandomString(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * Sinh email ngẫu nhiên để dùng trong TC đăng ký.
     * Ví dụ: testuser_a3f9k2@example.com
     */
    public static String generateRandomEmail() {
        return "testuser_" + generateRandomString(6) + "@example.com";
    }

    /**
     * Sinh số điện thoại ngẫu nhiên 10 số bắt đầu bằng 09.
     * Ví dụ: 0912345678
     */
    public static String generateRandomPhone() {
        String suffix = generateRandomString(8).replaceAll("[a-z]", "")
                + String.valueOf((int)(Math.random() * 100000000));
        // Đảm bảo đủ 8 chữ số phần sau
        String digits = "";
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            digits += random.nextInt(10);
        }
        return "09" + digits;
    }

    /**
     * Dừng luồng hiện tại một khoảng thời gian (ms).
     */
    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
