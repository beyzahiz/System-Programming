// Main sınıfı programın giril kısmısıdır.
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // örnek assembly kodları bir liste olarak tanımalnıyor
        List<String> inputLines = Arrays.asList(
            "ORG $8000", // programın başlangıç adresi
            "LDAA #$05", // A ya 5 değerini yükle
            "STAA $6000", // A daki değeri 6000 adresinde kaydet
            "END"
        );

        //assembly kodları parse(çözümleme) edilerek  Assembler nesnesi oluştur
        Assembler assembler = new Assembler();

        // ekrana çözümlenen komutları yazdır
        List<Instruction> parsed = assembler.parseAssembly(inputLines);
        System.out.println("Parsed Instructions:");
        for (Instruction inst : parsed) {
            System.out.println(inst); // döngü ile her bir nesneyi ekrana yazdır
        }
       // parse edilen komutlar makine diline çevirilir.
        List<String> output = assembler.generateObjectCode(parsed);
        System.out.println("\nGenerated Object Code:");
        for (String line : output) {
            System.out.println(line); // elde edilen makine kodları satır satır ekrana yazdırılır
        }
    }
}
// parse = makine metni anlayamadığı için metni makinenin anlayabileceği bir veri yapısına dönüştürme