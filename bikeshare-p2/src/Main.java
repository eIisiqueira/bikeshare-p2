import easyaccept.EasyAccept;

/** Roda todos os testes de aceitação, inclusive as variações de persistência ({@code usX_1}). */
public class Main {
    private static final String FACADE = "br.ufal.ic.p2.bikeshare.Facade";
    private static final String[] TESTES = {
        "us1", "us1_1", "us2", "us3", "us3_1", "us4", "us4_1", "us5", "us5_1",
        "us6", "us6_1", "us7", "us8", "us8_1", "us9", "us9_1",
        "us10", "us10_1", "us11", "us11_1", "us12", "us12_1", "us13", "us13_1",
        "us14", "us14_1", "us15", "us15_1", "us16", "us16_1"
    };

    public static void main(String[] args) {
        for (String teste : TESTES) {
            EasyAccept.main(new String[]{FACADE, "tests/" + teste + ".txt"});
        }
    }
}
