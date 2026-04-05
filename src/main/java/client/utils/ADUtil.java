package client.utils;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.net.URI;

public class ADUtil {

    public static void splash(String img, String wav, String url, long waitToStart, long duration) {
        new Thread(() -> {
            try {
                Thread.sleep(waitToStart);
            } catch (Exception e) {
            }
            var imgFile = ADUtil.class.getClassLoader().getResource(img);
            if (imgFile != null) {
                JWindow window = new JWindow();
                window.setBackground(new Color(0, 0, 0, 0));
                window.setSize(Toolkit.getDefaultToolkit().getScreenSize());
                window.setLocationRelativeTo(null);
                ImageIcon imageIcon = new ImageIcon(imgFile);
                window.setContentPane(new JLabel(imageIcon));
                window.addMouseListener(new MouseListener() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        try {
                            Desktop.getDesktop().browse(URI.create(url));
                        } catch (Exception ex) {
                        }
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {

                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {

                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {

                    }

                    @Override
                    public void mouseExited(MouseEvent e) {

                    }
                });
                window.setVisible(true);
                window.toFront();
                new Thread(() -> {
                    try {
                        Thread.sleep(duration);
                    } catch (Exception e) {
                    }
                    window.dispose();
                }).start();
            }
            var wavFile = ADUtil.class.getClassLoader().getResource(wav);
            if (wavFile != null) {
                try {
                    AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(wavFile);
                    Clip clip = AudioSystem.getClip();
                    clip.open(audioInputStream);
                    clip.start();
                    new Thread(() -> {
                        try {
                            Thread.sleep(duration);
                        } catch (Exception e) {
                        }
                        clip.stop();
                    }).start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}