package com.drummachine;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** A Java Swing drum machine with six playable sound pads. */
public class DrumMachineApp {
  private static final Logger LOGGER = Logger.getLogger(DrumMachineApp.class.getName());

  private static void playSound(String fileName, int volumePercent) {
    try {
      var soundUrl = DrumMachineApp.class.getResource("/sounds/" + fileName);

      if (soundUrl == null) {
        LOGGER.warning("Sound not found: " + fileName);
        return;
      }

      try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundUrl)) {

        Clip clip = AudioSystem.getClip();
        clip.open(audioStream);

        // Apply the selected volume before playing the sound
        float volume = Math.max(0, Math.min(100, volumePercent)) / 100.0f;

        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
          FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

          float decibels =
              volume == 0 ? gainControl.getMinimum() : (float) (20.0 * Math.log10(volume));

          gainControl.setValue(
              Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), decibels)));
        } else if (clip.isControlSupported(FloatControl.Type.VOLUME)) {
          FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.VOLUME);

          volumeControl.setValue(
              volumeControl.getMinimum()
                  + volume * (volumeControl.getMaximum() - volumeControl.getMinimum()));
        } else {
          LOGGER.warning("Audio volume control is not supported on this system");
        }

        clip.addLineListener(
            event -> {
              if (event.getType() == LineEvent.Type.STOP) {
                clip.close();
              }
            });

        clip.start();
      }

    } catch (Exception e) {
      LOGGER.log(Level.SEVERE, "Error playing sound: " + fileName, e);
    }
  }

  public static void main(String[] args) {

    LOGGER.setLevel(Level.FINE);

    ConsoleHandler consoleHandler = new ConsoleHandler();
    consoleHandler.setLevel(Level.FINE);

    LOGGER.setUseParentHandlers(false);
    LOGGER.addHandler(consoleHandler);

    try {
      FileHandler fileHandler = new FileHandler("drum-machine.log", true);
      fileHandler.setLevel(Level.FINE);
      fileHandler.setFormatter(new SimpleFormatter());

      LOGGER.addHandler(fileHandler);
    } catch (IOException e) {
      LOGGER.log(Level.WARNING, "Could not create log file", e);
    }

    SwingUtilities.invokeLater(
        () -> {

          // Create the main window
          JFrame frame = new JFrame("Drum Machine App");
          frame.setSize(600, 400);
          frame.setMinimumSize(new Dimension(480, 380));
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.setLayout(new BorderLayout(10, 10));

          // App title
          JLabel title = new JLabel("Drum Machine", SwingConstants.CENTER);
          title.setFont(new Font("Arial", Font.BOLD, 24));
          frame.add(title, BorderLayout.NORTH);

          // Area for the drum pads
          JPanel drumPanel = new JPanel(new GridLayout(2, 3, 10, 10));
          drumPanel.setBorder(BorderFactory.createTitledBorder("Drum Pads"));

          // Names of the drum pads
          String[] padNames = {"Hi-Hat", "Tom", "Cymbal", "Snare", "Kick", "Clap"};
          JLabel lastSoundLabel = new JLabel("Last Sound: None", SwingConstants.CENTER);
          // Volume slider from 0% to 100%
          JSlider volumeSlider = new JSlider(0, 100, 75);
          volumeSlider.setBorder(BorderFactory.createTitledBorder("Volume"));
          // Create a button for each drum pad
          for (String padName : padNames) {
            JButton padButton = new JButton(padName);

            padButton.addActionListener(
                e -> {
                  String soundFile = padName.toLowerCase().replace("-", "") + ".wav";

                  LOGGER.fine("Drum pad played: " + padName);

                  playSound(soundFile, volumeSlider.getValue());
                  lastSoundLabel.setText("Last Sound: " + padName);
                });

            drumPanel.add(padButton);
          }
          // Keyboard shortcuts for the six drum pads
          String[] keys = {"D", "Q", "W", "S", "A", "E"};

          for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            JButton button = (JButton) drumPanel.getComponent(i);
            button.setText(button.getText() + " [" + key + "]");
            String actionName = "play-" + key;

            drumPanel
                .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("pressed " + key), actionName);

            drumPanel
                .getActionMap()
                .put(
                    actionName,
                    new AbstractAction() {
                      @Override
                      public void actionPerformed(ActionEvent e) {
                        button.doClick();
                      }
                    });
          }
          frame.add(drumPanel, BorderLayout.CENTER);

          // Display and controls area
          JPanel bottomPanel = new JPanel(new GridLayout(4, 1));
          bottomPanel.add(lastSoundLabel);
          bottomPanel.add(volumeSlider);
          // Reset the drum machine to its default settings
          JButton resetButton = new JButton("Reset");

          resetButton.addActionListener(
              e -> {
                lastSoundLabel.setText("Last Sound: None");
                volumeSlider.setValue(75);
                LOGGER.info("Drum Machine reset to default settings");
              });

          bottomPanel.add(resetButton);
          // Display keyboard instructions across two lines
          JLabel keyboardInstructions =
              new JLabel(
                  "<html><center>"
                      + "A: Kick | S: Snare | D: Hi-Hat"
                      + "<br>"
                      + "Q: Tom | W: Cymbal | E: Clap"
                      + "</center></html>",
                  SwingConstants.CENTER);

          bottomPanel.add(keyboardInstructions);
          frame.add(bottomPanel, BorderLayout.SOUTH);

          // Show the window
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);
          LOGGER.info("Drum Machine App started successfully");
        });
  }
}
