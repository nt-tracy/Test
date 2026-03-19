/**
 *
 *  @author Tracewicz Natalia s33507
 *
 */

package zad1;

import javax.swing.SwingUtilities;

public class Main {
  public static void main(String[] args) {
    Service s = new Service("Poland");
    String weatherJson = s.getWeather("Warsaw");
    Double rate1 = s.getRateFor("USD");
    Double rate2 = s.getNBPRate();

    // Część uruchamiająca GUI
    SwingUtilities.invokeLater(() -> new GUI(s, weatherJson, rate1, rate2));
  }
}
