import java.util.HashMap;

public class InstructionSet {
    // Komutları ve opcode'ları tutan map
    private static final HashMap<String, String> opcodeMap = new HashMap<>();
    // Bu sınıf, assembly dilindeki komutları temsil eden instruction nesnelerini
    // oluşturur.
    // Bu sınıf, opcode'ları ve adresleme modlarını temsil eder.
    // opcode'lar, işlemcinin anlayabileceği makine dilindeki komutları temsil eder.
    // adresleme modları ise, komutun nasıl çalışacağını belirler.
    // Bu sınıf, opcode'ları ve adresleme modlarını temsil eden bir harita (HashMap)
    // içerir.
    // opcodeMap, opcode'ları ve adresleme modlarını temsil eden bir HashMap'tir.
    // HashMap, anahtar-değer çiftlerini saklar.
    // Yani opcodeMap, opcode'ları anahtar olarak alır ve adresleme modlarını değer
    // olarak saklar.
    static {
        // Yükleme ve Depolama Komutları
        opcodeMap.put("LDAA_IMMEDIATE", "86");
        opcodeMap.put("LDAA_DIRECT", "96");
        opcodeMap.put("LDAA_EXTENDED", "B6");
        opcodeMap.put("LDAA_INDEXED", "A6");

        opcodeMap.put("LDAB_IMMEDIATE", "C6");
        opcodeMap.put("LDAB_DIRECT", "D6");
        opcodeMap.put("LDAB_EXTENDED", "E6");
        opcodeMap.put("LDAB_INDEXED", "F6");

        opcodeMap.put("STAA_DIRECT", "97");
        opcodeMap.put("STAA_EXTENDED", "B7");
        opcodeMap.put("STAA_INDEXED", "A7");

        opcodeMap.put("STAB_DIRECT", "D7");
        opcodeMap.put("STAB_EXTENDED", "E7");
        opcodeMap.put("STAB_INDEXED", "F7");

        // Aritmetik Komutlar
        opcodeMap.put("ADDA_IMMEDIATE", "8B");
        opcodeMap.put("ADDA_DIRECT", "9B");
        opcodeMap.put("ADDA_EXTENDED", "BB");
        opcodeMap.put("ADDA_INDEXED", "AB");

        opcodeMap.put("ADDB_IMMEDIATE", "CB");
        opcodeMap.put("ADDB_DIRECT", "DB");
        opcodeMap.put("ADDB_EXTENDED", "EB");
        opcodeMap.put("ADDB_INDEXED", "FB");

        opcodeMap.put("SUBA_IMMEDIATE", "80");
        opcodeMap.put("SUBA_DIRECT", "90");
        opcodeMap.put("SUBA_EXTENDED", "B0");
        opcodeMap.put("SUBA_INDEXED", "A0");

        opcodeMap.put("SUBB_IMMEDIATE", "C0");
        opcodeMap.put("SUBB_DIRECT", "D0");
        opcodeMap.put("SUBB_EXTENDED", "E0");
        opcodeMap.put("SUBB_INDEXED", "F0");

        // Karşılaştırma Komutları
        opcodeMap.put("CMPA_IMMEDIATE", "81");
        opcodeMap.put("CMPA_DIRECT", "91");
        opcodeMap.put("CMPA_EXTENDED", "B1");
        opcodeMap.put("CMPA_INDEXED", "A1");

        opcodeMap.put("CMPB_IMMEDIATE", "C1");
        opcodeMap.put("CMPB_DIRECT", "D1");
        opcodeMap.put("CMPB_EXTENDED", "E1");
        opcodeMap.put("CMPB_INDEXED", "F1");

        // Dallanma Komutları
        opcodeMap.put("JMP_EXTENDED", "7E");
        opcodeMap.put("JMP_INDEXED", "6E");
        opcodeMap.put("JSR_EXTENDED", "BD");
        opcodeMap.put("JSR_INDEXED", "AD");
        opcodeMap.put("BRA_RELATIVE", "20");
        opcodeMap.put("BEQ_RELATIVE", "27");
        opcodeMap.put("BNE_RELATIVE", "26");
        opcodeMap.put("BCC_RELATIVE", "24");
        opcodeMap.put("BCS_RELATIVE", "25");
        opcodeMap.put("BPL_RELATIVE", "2A");
        opcodeMap.put("BMI_RELATIVE", "2B");

        // Yığın İşlemleri
        opcodeMap.put("PSHA_INHERENT", "36");
        opcodeMap.put("PULA_INHERENT", "32");
        opcodeMap.put("PSHB_INHERENT", "37");
        opcodeMap.put("PULB_INHERENT", "33");

        // Diğer Komutlar
        opcodeMap.put("NOP_INHERENT", "01");
        opcodeMap.put("CLRA_INHERENT", "4F");
        opcodeMap.put("CLRB_INHERENT", "5F");
        opcodeMap.put("TAB_INHERENT", "16");
        opcodeMap.put("TBA_INHERENT", "17");
        opcodeMap.put("INCA_INHERENT", "4C");
        opcodeMap.put("INCB_INHERENT", "5C");
        opcodeMap.put("DECA_INHERENT", "4A");
        opcodeMap.put("DECB_INHERENT", "5A");
    }
// bir komutun opcode unu döndürür
    public static String getOpcode(String mnemonic, String addressingMode) {
        return opcodeMap.getOrDefault(mnemonic + "_" + addressingMode, "??");
    }
// bir komutun geçerli olup olmadığını kontrol eder
    public static boolean isValidInstruction(String mnemonic, String addressingMode) {
        return opcodeMap.containsKey(mnemonic + "_" + addressingMode);
    }
    // bir komut için desteklenen adresleme modları döndürülür
    // adresleme modu = bir komut çalışırken veriyi nasıl bulup kullandığı ör: doğrudan adresleme 

    public static String[] getSupportedAddressingModes(String mnemonic) {
        return opcodeMap.keySet().stream()
                .filter(key -> key.startsWith(mnemonic + "_"))
                .map(key -> key.substring(mnemonic.length() + 1))
                .toArray(String[]::new);
    }
}

// opcode nedir?
// opcode bir işlemcinin anlayabileceği makine dilindeki komutun sayısal karşılığıdır.
// ör: LDAA  #$05 MAKİNE DİLİNDE : 86 05. Buradaki 86 opcode. Makine 86 yı görünce yükleme yapması gerektiğini anlar.

// Bu sınıfta komutların sayısal karşılıklarını tanımladık.
// Bu sınıf:
// Komutları opcode lara çevirir.
// Adresleme modlarını kontrol eder. Geçerli mi diye bakar.
// Desteklenen modları listeler. Hangi adresleme var gösterir.
