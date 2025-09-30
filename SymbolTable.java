// bu sınıf etiketleri ve adresleri yönetir
import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    private Map<String, Integer> symbols; // etiketleri ve adresleri tutan map
    private Map<String, Integer> forwardReferences; // henüz tanımlanmamış etiketleri tutan map


// yapıcı metod ile boş bir sembol tablosu oluşturulur (ileri referanslar)
    public SymbolTable() {
        symbols = new HashMap<>();
        forwardReferences = new HashMap<>();
    }
// bir etiket ilk defa tanımlanırsa tabloya eklenir. eğer iki kez tanımlanmış etiket varsa hata verir.
// daha önce ileri referans kullanılmışsa o kaydı temizler.
    public void addSymbol(String label, int address) {
        if (symbols.containsKey(label)) {
            throw new AssemblerException("Etiket '" + label + "' zaten tanımlanmış.");
        }
        symbols.put(label, address);

        // İleri referansları kontrol et
        if (forwardReferences.containsKey(label)) {
            // TODO: İleri referansı çözme işlemi
            forwardReferences.remove(label);
        }
    }

// eğer bir etiket kodda önce kullanılıp sonra tanımlanıyorsa geçici olarak bu listeye eklenir.
    public void addForwardReference(String label, int address) {
        if (!symbols.containsKey(label)) {
            forwardReferences.put(label, address);
        }
    }

// etiketin hangi adreste tanımlandığını verir. eğer tanımlanmamışsa hata verir.
    public int getAddress(String label) {
        if (!symbols.containsKey(label)) {
            throw new AssemblerException("Tanımlanmamış etiket: " + label);
        }
        return symbols.get(label);
    }

// kontroller


    public boolean hasSymbol(String label) {
        return symbols.containsKey(label); // bu etiket var mı?
    }

    public boolean hasForwardReferences() {
        return !forwardReferences.isEmpty(); // hala çözülmemiş ileri referans var mı?
    }

    public void clear() {
        symbols.clear();
        forwardReferences.clear();
    }
}

class AssemblerException extends RuntimeException {
    public AssemblerException(String message) { // özel hata mesajı fırlatır. örneğin aynı etiket iki kere tanımlanmışsa kullanıcıya hata gönderilir.
        super(message);
    }
}

// SymbolTable ne işe yarar? etiket ve adres eşleşmelerini saklar. LOOP -> 0x13 gibi
// henüz tanımlanmamış etiketleri geçici olarak saklar
// aynı etiket iki kere tanımlanırsa hata verir

// ÖRNEK:
// BRA LOOP ....  LOOP : NOP (önce kullanıyor sonra tanımlanıyor)
// Bu durumda LOOP için önce addForwardReference çalışır. Yani geçici olarak listeye alınır.
// Sonra addSymbol ile etiket tanımlanır ve bunu çözer.