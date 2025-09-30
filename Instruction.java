public class Instruction {
    private String label;
    private String mnemonic;
    private String operand;
    //bu sınıfta assemly ve makine dili komutunu temsil ediyoruz.
    // tek bir komutu temsil ederiz.
    //komutun bir etiketi(label), bir mnemonik (mnemonic) ve bir operand (operand) var.
    //etiket komutun adını temsil eder. mnemonik komutun işlevini temsil eder. operand ise komutun alacağı değeri temsil eder.

    //bu sınıfın yapıcı metodu etiketi, mnemonik ve operandı alır ve bunları sınıfın değişkenlerine atar.
    // yapıcı bir metot sınıfın bir nesnesi oluşturulduğunda otomatik olarak çağrılır ve nesnenin başlangıç durumunu ayarlar.
    public Instruction(String label, String mnemonic, String operand) {
        this.label = label; // komut etiketi
        this.mnemonic = mnemonic; // komut kısaltması ör: LDAA
        this.operand = operand; // komutun işlenecek değeri
    }

    public String getLabel() {
        return label;
    }
    //getter metotları sınıfın değişkenlerine dışarıdan erişim sağlamak için kullanılıyoruz.

    public String getMnemonic() {
        return mnemonic;
    }

    public String getOperand() {
        return operand;
    }

    @Override
    public String toString() {
        return (label != null ? label + ": " : "") + mnemonic + " " + operand;
    }
}
//bu sınıfın amacı assembly dilindeki bir komutu temsil etmektir.
//etiket, mnemonik ve operand değişkenleri ile komutun adını, işlevini ve alacağı değeri saklar. yani assembly komutunu alıyor sonrasında bunu nesne olarak tutmayı sağlıyor.
//komutları nesne olarak tutmak için kullanıcaz.

// biz burada tek bir assembly satırını aldık onu parçalayıp anlamlı bir nesne haline getirdik. Bunu kodu daha düzenli hale getirmek, komutlar arasında dolaşabilmek ve hataları daha kolay yakalayabilmek için yaptık.
