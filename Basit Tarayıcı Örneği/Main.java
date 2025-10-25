import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static String dosyaOku(String dosya) {
        String dosyaİcerigi = "";
        try {
            File file = new File(dosya);
            Scanner scanner = new Scanner(file);

            while(scanner.hasNextLine()){
                dosyaİcerigi += (scanner.nextLine() + "\n");
            }
            scanner.close();

        }
        catch (FileNotFoundException e) {
            System.err.println("\nHATA!!! Dosya okunamadı. Lütfen yolu kontrol edin.");
        }

        return dosyaİcerigi;
    }
    static List<String> Tokenizer(String htmlKodu) {
        //Tagları dönecek liste
        List<String> tokens = new ArrayList<>();
        //Geçici değişken
        StringBuilder currentToken = new StringBuilder();
        for (int i = 0; i < htmlKodu.length(); i++) {
            //Tag açılışı
            if (htmlKodu.charAt(i) == '<') {
                // Tag açıldığında tag dışı eski bir şey varsa ekle
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
                // Tag açılış parantezini ekle
                currentToken.append(htmlKodu.charAt(i));
            }
            //Tag kapanışı
            else if (htmlKodu.charAt(i) == '>') {
                //Tagı string değişkene ekle
                currentToken.append(htmlKodu.charAt(i));
                // Tag kapandığı için tagı ekle
                tokens.add(currentToken.toString());
                //Geçici değişkeni sıfırla
                currentToken.setLength(0);
            }
            //Tag giriş-çıkışı yoksa karakteri geçici değişkene aktar
            else {
                currentToken.append(htmlKodu.charAt(i));
            }
        }
//Son olarak bir şey kaldıysa onu da ekle
        if (currentToken.length() > 0)
            tokens.add(currentToken.toString());

        return tokens;
    }

    private static void ParseAndGUI_html(List<String> tokens) {
        // 1. JFrame (Ana Pencere) Nesnesini Oluşturma
        JFrame frame = new JFrame("Yükleniyor...");
        // 2. Pencerenin Kapanma Davranışını Ayarlama
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // 3. Pencerenin Boyutunu Belirleme
        frame.setSize(800, 600);
        // 4. Pencerenin Ekranın Ortasında Çıkmasını Sağlama
        frame.setLocationRelativeTo(null);

        // --- Ana Panel ve Kaydırma Çubuğu ---
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JScrollPane scrollPane = new JScrollPane(panel); // Kaydırma çubuğu eklendi
        frame.add(scrollPane);

        // --- Durum Değişkenleri ---
        boolean isInsideBody = false;
        boolean isInsideTitle = false;
        String currentTag = null;

        boolean isInsideButton = false;
        StringBuilder buttonTextBuffer = new StringBuilder();

        if (tokens.isEmpty()) {
            panel.add(new JLabel("HATA: Dosya içeriği okunamadı veya boş."));
        }

        final String TAGS = "h[1-6]|p|span|label|button|a|input";

        for (String token : tokens) {

            // Tag Kontrolü
            if (token.startsWith("<")) {
                String tagName = token.substring(1, token.length() - 1);

                // Kapanış tagı
                if (tagName.startsWith("/")) {
                    String closingTag = tagName.substring(1);

                    if (closingTag.equals("title")) {
                        isInsideTitle = false;
                    }
                    else if (closingTag.equals("body")) {
                        isInsideBody = false;
                    }
                    // BUTTON kapanışı
                    else if (closingTag.equals("button")) {
                        // Kapanışta butonu oluştur ve arabelleği temizle
                        JButton button = new JButton(buttonTextBuffer.toString().trim());
                        button.setAlignmentX(Component.LEFT_ALIGNMENT);
                        panel.add(button);

                        isInsideButton = false;
                        buttonTextBuffer.setLength(0);
                        currentTag = null;
                    }
                    // Diğer Etiket kapanışları
                    else if (closingTag.matches(TAGS.replaceAll("\\|input", ""))) { // input hariç tüm etiketler
                        // Eğer button içinde değilsek tag durumunu temizle
                        if (!isInsideButton) {
                            currentTag = null;
                        }
                    }
                }
                // Açılış tagı
                else {
                    if (tagName.equals("body")) {
                        isInsideBody = true;
                    }
                    else if (tagName.equals("title")) {
                        isInsideTitle = true;
                    }
                    // INPUT ETİKETİ İŞLEME
                    else if (isInsideBody && tagName.equals("input")) {
                        JTextField textField = new JTextField(30);
                        textField.setMaximumSize(new Dimension(150, 20));
                        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
                        panel.add(textField);
                    }
                    // BUTTON açılışı
                    else if (isInsideBody && tagName.equals("button")) {
                        isInsideButton = true;
                        currentTag = tagName;
                    }
                    // Diğer Etiket açılışları
                    else if (isInsideBody && tagName.matches(TAGS.replaceAll("\\|input|button", ""))) {
                        currentTag = tagName;
                    }
                }
            }

            else {
                if (isInsideTitle) {
                    frame.setTitle(token);
                }
                else if (isInsideBody && token.trim().length() > 0) {

                    // Buton içindeysek, metni arabelleğe topla ve render'ı atla
                    if (isInsideButton) {
                        buttonTextBuffer.append(token).append(" ");
                        continue;
                    }

                    if (currentTag != null) {

                        if (currentTag.equals("a")) {
                            JLabel label = new JLabel();

                            label.setText("<html><u>" + token + "</u></html>");
                            label.setForeground(Color.BLUE);
                            label.setCursor(new Cursor(Cursor.HAND_CURSOR));
                            label.setFont(new Font("Arial", Font.PLAIN, 12));
                            label.setAlignmentX(Component.LEFT_ALIGNMENT);
                            panel.add(label);
                        }

                        else {
                            JLabel label = new JLabel(token);
                            Font font = new Font("Arial", Font.PLAIN, 12); // Varsayılan font

                            // Başlık Etiketi (H1-H6)
                            if (currentTag.matches("h[1-6]")) {
                                int level = Character.getNumericValue(currentTag.charAt(1));
                                int fontSize = 28 - (level * 3);
                                if(fontSize < 10) fontSize = 10;

                                font = new Font("Arial", Font.BOLD, fontSize);
                            }
                            // Paragraf, Span veya Label Etiketi (P, SPAN, LABEL)
                            else if (currentTag.matches("p|span|label")) {
                                font = new Font("Arial", Font.PLAIN, 12);
                            }

                            // Fontu ayarla ve ana panele ekle.
                            label.setFont(font);
                            label.setAlignmentX(Component.LEFT_ALIGNMENT); // Eklenen tüm etiketleri sola hizala
                            panel.add(label);
                        }
                    }
                    else {
                        // Bir tag içinde olmayan BODY metinleri (placeholder)
                        panel.add(new JLabel("Tag dışı metin: " + token));
                    }
                }
            }
        }
        // 5. Pencereyi Görünür Hale Getirme
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Lütfen dosya yolunu giriniz: ");
        String dosya = input.nextLine();
        List<String> tokens = Tokenizer(dosyaOku(dosya));
        ParseAndGUI_html(tokens);
    }
}