// Bu sınıf operandı inceleyerek o operandın hangi adresleme modunu kullanacağını bulmaya çalışıyor
// Ayrıca operandın değerini almayı ve geçerli olup olmadığını kontrol etmeyi sağlıyor.
public class AddressingModeResolver {
    public static String resolve(String operand) {
        if (operand == null || operand.isEmpty()) {
            return "INHERENT";
        }

        // İmmediate adresleme (#)
        if (operand.startsWith("#")) {
            return "IMMEDIATE";
        }
        
        // Direct adresleme ($00-$FF)
        if (operand.startsWith("$") && operand.length() == 3) {
            return "DIRECT";
        }
        
        // Extended adresleme ($0000-$FFFF)
        if (operand.startsWith("$") && operand.length() == 5) {
            return "EXTENDED";
        }
        
        // Indexed adresleme (X)
        if (operand.endsWith(",X")) {
            return "INDEXED";
        }
        
        // Relative adresleme (dallanma komutları için)
        if (operand.startsWith("$") && operand.length() <= 5) {
            return "RELATIVE";
        }
        
        // Etiket referansı
        if (!operand.startsWith("$") && !operand.startsWith("#")) {
            return "EXTENDED"; // Varsayılan olarak extended adresleme
        }

        return "UNKNOWN";
    }
    
    // operandın içindeki değeri 16 lık sistemde sayı olarak döner
    // sayıyı çeviremezse 0 döndürür
    public static int getOperandValue(String operand) {
        if (operand == null || operand.isEmpty()) {
            return 0;
        }
        
        // İmmediate ve direct adresleme için değeri çıkar
        String cleanOperand = operand.replace("#", "").replace("$", "").replace(",X", "");
        try {
            return Integer.parseInt(cleanOperand, 16);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    // operandın verilen adresleme moduna uygun olup olmadığını kontrol eder
    // Örneğin, adresleme modu "IMMEDIATE" ise operandın # ile başlaması gerekir.
    public static boolean isValidOperand(String operand, String addressingMode) {
        if (operand == null || operand.isEmpty()) {
            return addressingMode.equals("INHERENT");
        }
        
        switch (addressingMode) {
            case "IMMEDIATE":
                return operand.startsWith("#");
            case "DIRECT":
                return operand.startsWith("$") && operand.length() == 3;
            case "EXTENDED":
                return operand.startsWith("$") && operand.length() == 5;
            case "INDEXED":
                return operand.endsWith(",X");
            case "RELATIVE":
                return operand.startsWith("$") && operand.length() <= 5;
            default:
                return false;
        }
    }
}

// operand nedir?
// LDAA #05 dediğimizde #05 operand. Yani bir komutun kullandığı veri ya da adres