package renderer3d;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;

import javax.swing.JPanel;

public class MyPanel extends JPanel {
	public Camera camera;

	private static final long serialVersionUID = 1L;

	public MyPanel(Camera camera) {
		setPreferredSize(new Dimension(800, 800));
		this.camera = camera;
	}

	@Override
	public void paintComponent(Graphics g) {
		Image img = camera.generateImage(800, 800, Color.decode("#87CEEB").getRGB());

		g.drawImage(img, 0, 0, getWidth(), getHeight(), null);
	}
}
