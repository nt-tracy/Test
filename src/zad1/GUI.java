package zad1;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GUI extends JFrame {
    private Service service;
    private JButton button;
    private JTextField textField;
    private JPanel main;
    private JPanel webPage;
    private JLabel infos;


    public GUI(Service service, String initialWeather, Double initialRate1, Double initialRate2) {
        this.service = service;

        // 1. Podstawowa konfiguracja okna
        this.add(main);
//        this.setContentPane(main); // Używamy setContentPane zamiast add(main) dla IntelliJ GUI Designer
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setSize(800, 600);
        this.setLocationRelativeTo(null);

        JFXPanel jfxPanel = new JFXPanel();
        webPage.setLayout(new BorderLayout());
        webPage.add(jfxPanel, BorderLayout.CENTER);

        infos.setText("Informacje");
        final WebView[] webViewWrapper = new WebView[1];
        Platform.runLater(() -> {
            webViewWrapper[0] = new WebView();
            jfxPanel.setScene(new Scene(webViewWrapper[0]));
        });

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String city = textField.getText();
                if (city.isEmpty()) return;

                // Pobieranie nowych danych
                String json = service.getWeather(city);
                String temp = service.getTemperatureFromJSON(json);
                Double r1 = service.getRateFor("USD");
                Double r2 = service.getNBPRate();

                // Aktualizacja UI
                infos.setText("<html>Miasto: " + city + "<br>" +
                        "Temperatura: " + temp + "<br>" +
                        "Kurs USD: " + r1 + "<br>" +
                        "NBP (PLN/" + service.getCountry() + "): " + r2 + "</html>");

                // Aktualizacja strony Wiki
                Platform.runLater(() -> {
                    if (webViewWrapper[0] != null) {
                        webViewWrapper[0].getEngine().load("https://pl.wikipedia.org/wiki/" + city);
                    }
                });
            }
        });

        this.setVisible(true); // Ustawiamy widoczność na samym końcu
    }
}
