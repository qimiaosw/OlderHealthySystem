package com.elderlyhealth.olderhealthysystem.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordUtil {

    // BCrypt 加密器
    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // BCrypt 工作因子（强度），值越大越安全但越慢，默认是10
    private static final int BCRYPT_STRENGTH = 12;

    /**
     * 加密密码
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encodePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("原始密码不能为空");
        }
        if (encodedPassword == null || encodedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("加密密码不能为空");
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 验证密码强度
     * @param password 密码
     * @return 密码强度信息
     */
    public static PasswordStrength checkPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return PasswordStrength.TOO_SHORT;
        }

        int length = password.length();
        boolean hasLower = false;
        boolean hasUpper = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }

        int score = 0;
        if (length >= 8) score++;
        if (length >= 12) score++;
        if (hasLower) score++;
        if (hasUpper) score++;
        if (hasDigit) score++;
        if (hasSpecial) score++;

        if (score < 3) return PasswordStrength.WEAK;
        if (score < 5) return PasswordStrength.MEDIUM;
        return PasswordStrength.STRONG;
    }

    /**
     * 生成随机密码
     * @param length 密码长度
     * @return 随机密码
     */
    public static String generateRandomPassword(int length) {
        if (length < 8) {
            length = 8; // 最小长度8位
        }

        String upperCaseLetters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCaseLetters = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String specialCharacters = "!@#$%^&*()-_=+[]{}|;:,.<>?";
        String allChars = upperCaseLetters + lowerCaseLetters + numbers + specialCharacters;

        StringBuilder password = new StringBuilder();

        // 确保密码包含每种类型的字符
        password.append(upperCaseLetters.charAt((int) (Math.random() * upperCaseLetters.length())));
        password.append(lowerCaseLetters.charAt((int) (Math.random() * lowerCaseLetters.length())));
        password.append(numbers.charAt((int) (Math.random() * numbers.length())));
        password.append(specialCharacters.charAt((int) (Math.random() * specialCharacters.length())));

        // 填充剩余长度
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt((int) (Math.random() * allChars.length())));
        }

        // 打乱顺序
        return shuffleString(password.toString());
    }

    /**
     * 打乱字符串顺序
     */
    private static String shuffleString(String input) {
        char[] characters = input.toCharArray();
        for (int i = 0; i < characters.length; i++) {
            int randomIndex = (int) (Math.random() * characters.length);
            char temp = characters[i];
            characters[i] = characters[randomIndex];
            characters[randomIndex] = temp;
        }
        return new String(characters);
    }

    /**
     * 验证密码是否符合要求
     * @param password 密码
     * @return 验证结果
     */
    public static PasswordValidationResult validatePassword(String password) {
        PasswordValidationResult result = new PasswordValidationResult();

        if (password == null || password.isEmpty()) {
            result.setValid(false);
            result.addError("密码不能为空");
            return result;
        }

        int length = password.length();
        if (length < 6) {
            result.setValid(false);
            result.addError("密码长度不能少于6个字符");
        } else if (length > 20) {
            result.setValid(false);
            result.addError("密码长度不能超过20个字符");
        }

        // 检查是否包含空格
        if (password.contains(" ")) {
            result.setValid(false);
            result.addError("密码不能包含空格");
        }

        // 检查常见弱密码
        if (isCommonWeakPassword(password)) {
            result.setValid(false);
            result.addError("密码过于简单，请使用更复杂的密码");
        }

        // 检查密码强度
        PasswordStrength strength = checkPasswordStrength(password);
        result.setStrength(strength);

        if (result.isValid() && strength == PasswordStrength.WEAK) {
            result.addWarning("密码强度较弱，建议使用字母、数字和特殊字符组合");
        }

        return result;
    }

    /**
     * 检查是否为常见弱密码
     */
    private static boolean isCommonWeakPassword(String password) {
        String[] weakPasswords = {
                "123456", "password", "12345678", "qwerty", "123456789",
                "12345", "1234", "111111", "1234567", "dragon",
                "123123", "baseball", "abc123", "football", "monkey",
                "letmein", "696969", "shadow", "master", "666666",
                "qwertyuiop", "123321", "mustang", "1234567890",
                "michael", "654321", "superman", "1qaz2wsx", "7777777",
                "121212", "000000", "qazwsx", "123qwe", "killer",
                "trustno1", "jordan", "jennifer", "zxcvbnm", "asdfgh",
                "hunter", "buster", "soccer", "harley", "batman",
                "andrew", "tigger", "sunshine", "iloveyou", "2000"
        };

        String lowerPassword = password.toLowerCase();
        for (String weak : weakPasswords) {
            if (lowerPassword.equals(weak)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 生成密码盐（可选，BCrypt内部已包含盐）
     */
    public static String generateSalt() {
        return java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * 创建带有强度配置的密码编码器
     */
    public static PasswordEncoder createCustomPasswordEncoder(int strength) {
        return new BCryptPasswordEncoder(strength);
    }

    /**
     * 获取当前使用的密码编码器
     */
    public static PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    /**
     * 密码强度枚举
     */
    public enum PasswordStrength {
        TOO_SHORT("太短"),
        WEAK("弱"),
        MEDIUM("中等"),
        STRONG("强");

        private final String description;

        PasswordStrength(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 密码验证结果类
     */
    public static class PasswordValidationResult {
        private boolean valid = true;
        private PasswordStrength strength = PasswordStrength.WEAK;
        private java.util.List<String> errors = new java.util.ArrayList<>();
        private java.util.List<String> warnings = new java.util.ArrayList<>();

        public boolean isValid() {
            return valid && errors.isEmpty();
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public PasswordStrength getStrength() {
            return strength;
        }

        public void setStrength(PasswordStrength strength) {
            this.strength = strength;
        }

        public java.util.List<String> getErrors() {
            return errors;
        }

        public void addError(String error) {
            this.errors.add(error);
        }

        public java.util.List<String> getWarnings() {
            return warnings;
        }

        public void addWarning(String warning) {
            this.warnings.add(warning);
        }

        public String getErrorMessages() {
            return String.join("; ", errors);
        }

        public String getWarningMessages() {
            return String.join("; ", warnings);
        }

        @Override
        public String toString() {
            return "PasswordValidationResult{" +
                    "valid=" + valid +
                    ", strength=" + strength +
                    ", errors=" + errors +
                    ", warnings=" + warnings +
                    '}';
        }
    }
}