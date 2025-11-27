package com.observer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

interface Subject {
    void registerObserver(Observer o);

    void removeObserver(Observer o);

    void notifyObservers();
}

interface Observer {
    void update(float temp, float humidity, float pressure);
}

class WeatherData implements Subject {
    private final ArrayList<Observer> observers = new ArrayList<>();
    private float temperature;
    private float humidity;
    private float pressure;

    public void registerObserver(Observer o) {
        observers.add(o);
    }

    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(temperature, humidity, pressure);
        }
    }

    public void setMeasurements(float temperature, float humidity, float pressure) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        notifyObservers();
    }
}

class GlassPanel extends JPanel {
    public GlassPanel() {
        setOpaque(false);
        setBorder(new EmptyBorder(10, 15, 10, 15));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gp = new GradientPaint(
                0, 0, new Color(255, 255, 255, 180),
                0, getHeight(), new Color(255, 255, 255, 120));
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);

        g2.setColor(new Color(255, 255, 255, 210));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);

        g2.dispose();
        super.paintComponent(g);
    }
}

class HeaderPanel extends GlassPanel implements Observer {
    private final JLabel tempLabel = new JLabel("0°C");
    private final JLabel conditionLabel = new JLabel("Sunny");

    public HeaderPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(350, 140));

        JLabel cityLabel = new JLabel("Athens");
        cityLabel.setFont(new Font("Inter", Font.BOLD, 26));
        cityLabel.setForeground(new Color(20, 60, 120));

        tempLabel.setFont(new Font("Inter", Font.BOLD, 40));
        tempLabel.setForeground(new Color(20, 60, 120));

        conditionLabel.setFont(new Font("Inter", Font.PLAIN, 18));
        conditionLabel.setForeground(new Color(40, 90, 150));

        JPanel textPanel = new JPanel(new GridLayout(3, 1));
        textPanel.setOpaque(false);
        textPanel.add(cityLabel);
        textPanel.add(tempLabel);
        textPanel.add(conditionLabel);

        JLabel icon = new JLabel("⛅");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icon.setHorizontalAlignment(SwingConstants.CENTER);

        add(icon, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);
    }

    @Override
    public void update(float temp, float humidity, float pressure) {
        tempLabel.setText(Math.round(temp) + "°C");
        if (humidity > 80)
            conditionLabel.setText("Rainy");
        else if (humidity > 60)
            conditionLabel.setText("Cloudy");
        else
            conditionLabel.setText("Sunny");
    }
}

class ForecastPanel extends GlassPanel implements Observer {
    private final JLabel[] labels = new JLabel[4];

    public ForecastPanel() {
        setLayout(new GridLayout(1, 4, 8, 0));
        setPreferredSize(new Dimension(350, 110));

        String[] time = { "Now", "13:00", "15:00", "17:00" };

        for (int i = 0; i < labels.length; i++) {
            JPanel card = new JPanel(new GridLayout(3, 1));
            card.setOpaque(false);

            JLabel t = new JLabel(time[i], SwingConstants.CENTER);
            t.setFont(new Font("Inter", Font.PLAIN, 12));

            JLabel icon = new JLabel("   ☀️", SwingConstants.CENTER);
            icon.setFont(new Font("Inter", Font.PLAIN, 20));

            JLabel temp = new JLabel("0°C", SwingConstants.CENTER);
            temp.setFont(new Font("Inter", Font.BOLD, 14));
            labels[i] = temp;

            card.add(t);
            card.add(icon);
            card.add(temp);
            add(card);
        }
    }

    @Override
    public void update(float temp, float humidity, float pressure) {
        for (int i = 0; i < labels.length; i++) {
            float offset = (i - 1) * 1.5f;
            labels[i].setText(Math.round(temp + offset) + "°C");
        }
    }
}

class DetailPanel extends GlassPanel implements Observer {
    private final JLabel tempValue = new JLabel("-");
    private final JLabel humidityValue = new JLabel("-");
    private final JLabel pressureValue = new JLabel("-");

    public DetailPanel() {
        setLayout(new GridLayout(2, 3, 10, 10));
        setPreferredSize(new Dimension(350, 125));

        addDetail("Temperature", tempValue);
        addDetail("Humidity", humidityValue);
        addDetail("Pressure", pressureValue);

        addDetail("UV Index", new JLabel("2 - Weak"));
        addDetail("Wind", new JLabel("Breeze"));
        addDetail("Visibility", new JLabel("10 km"));
    }

    private void addDetail(String t, JLabel v) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel label = new JLabel(t, SwingConstants.CENTER);
        label.setFont(new Font("Inter", Font.PLAIN, 12));
        label.setForeground(new Color(60, 90, 140));

        v.setFont(new Font("Inter", Font.BOLD, 14));
        v.setForeground(new Color(20, 60, 120));
        v.setHorizontalAlignment(SwingConstants.CENTER);

        p.add(label, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        add(p);
    }

    @Override
    public void update(float temp, float humidity, float pressure) {
        tempValue.setText(Math.round(temp) + "°C");
        humidityValue.setText(Math.round(humidity) + "%");
        pressureValue.setText(Math.round(pressure) + " hPa");
    }
}

class StatisticsPanel extends GlassPanel implements Observer {
    private float maxTemp = Float.MIN_VALUE;
    private float minTemp = Float.MAX_VALUE;
    private float tempSum = 0;
    private int numReadings = 0;

    private final JLabel avgLabel = new JLabel("-");
    private final JLabel maxLabel = new JLabel("-");
    private final JLabel minLabel = new JLabel("-");

    public StatisticsPanel() {
        setLayout(new GridLayout(1, 3, 10, 0));
        setPreferredSize(new Dimension(350, 70));

        addStat("Avg Temp", avgLabel);
        addStat("Max Temp", maxLabel);
        addStat("Min Temp", minLabel);
    }

    private void addStat(String title, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Inter", Font.PLAIN, 12));
        t.setForeground(new Color(60, 90, 140));

        value.setFont(new Font("Inter", Font.BOLD, 16));
        value.setForeground(new Color(20, 60, 120));
        value.setHorizontalAlignment(SwingConstants.CENTER);

        p.add(t);
        p.add(value);
        add(p);
    }

    @Override
    public void update(float temp, float humidity, float pressure) {
        tempSum += temp;
        numReadings++;
        maxTemp = Math.max(maxTemp, temp);
        minTemp = Math.min(minTemp, temp);

        avgLabel.setText(Math.round(tempSum / numReadings) + "°C");
        maxLabel.setText(Math.round(maxTemp) + "°C");
        minLabel.setText(Math.round(minTemp) + "°C");
    }
}

public class WeatherStationSwing extends JFrame {
    private final WeatherData weatherData = new WeatherData();
    private final Random random = new Random();

    public WeatherStationSwing() {
        super("Weather Station - Observer Pattern");

        getContentPane().setBackground(new Color(0, 145, 199));
        setLayout(new GridBagLayout());

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        HeaderPanel header = new HeaderPanel();
        ForecastPanel forecast = new ForecastPanel();
        DetailPanel detail = new DetailPanel();
        StatisticsPanel stats = new StatisticsPanel();

        weatherData.registerObserver(header);
        weatherData.registerObserver(forecast);
        weatherData.registerObserver(detail);
        weatherData.registerObserver(stats);

        column.add(header);
        column.add(Box.createVerticalStrut(10));
        column.add(forecast);
        column.add(Box.createVerticalStrut(10));
        column.add(detail);
        column.add(Box.createVerticalStrut(10));
        column.add(stats);
        column.add(Box.createVerticalStrut(15));

        JButton updateBtn = new JButton("Update Weather");
        updateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateBtn.setFocusPainted(false);
        updateBtn.setFont(new Font("Inter", Font.BOLD, 16));
        updateBtn.setBackground(Color.WHITE);
        updateBtn.setForeground(new Color(20, 60, 120));
        updateBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(20, 60, 120), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        updateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        updateBtn.setOpaque(true);

        updateBtn.addActionListener(e -> {
            float temp = 20 + random.nextFloat() * 15;
            float hum = 40 + random.nextFloat() * 60;
            float pres = 990 + random.nextFloat() * 30;
            weatherData.setMeasurements(temp, hum, pres);
        });

        column.add(updateBtn);
        add(column);

        setSize(420, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        weatherData.setMeasurements(27, 59, 1010);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(WeatherStationSwing::new);
    }
}