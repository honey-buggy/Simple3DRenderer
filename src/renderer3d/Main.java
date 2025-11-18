package renderer3d;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.Random;

import javax.swing.JFrame;

import renderer3d.Mesh.Face;

public class Main {
	private static final float MOUSE_SENSITIVITY = 0.01f;
	private static final float ARROW_KEY_SENSIVITY = 0.05f;

	private static boolean[] keysPressed = new boolean[100000];
	public static int px = 0;
	public static int py = 0;

	public static void main(String[] args) throws InterruptedException {
		Mesh mesh = new Mesh();
		Camera camera = new Camera(mesh);

		JFrame frame = new JFrame();
		MyPanel panel = new MyPanel(camera);

		Random random = new Random(67);

		int SIZE = 200;
		float SPACING = 1f;

		for (int z = 0; z <= SIZE; z++) {
			for (int x = 0; x <= SIZE; x++) {
				mesh.vertices.add(new float[] { x * SPACING, 0f, z * SPACING });
			}
		}

		for (int z = 0; z < SIZE; z++) {
			for (int x = 0; x < SIZE; x++) {

				int v0 = z * (SIZE + 1) + x;
				int v1 = v0 + 1;
				int v2 = v0 + (SIZE + 1);
				int v3 = v2 + 1;

				int color = random.nextInt();

				mesh.faces.add(new Face(v0, v2, v1, color));
				mesh.faces.add(new Face(v1, v2, v3, color));
			}
		}

		frame.add(panel);
		frame.pack();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);

		frame.addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
			}

			@Override
			public void keyPressed(KeyEvent e) {
				keysPressed[e.getKeyCode()] = true;
			}

			@Override
			public void keyReleased(KeyEvent e) {
				keysPressed[e.getKeyCode()] = false;
			}
		});

		frame.addMouseWheelListener(new MouseWheelListener() {

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				camera.fov += e.getPreciseWheelRotation() * 0.01;

				camera.fov = Math.max(camera.fov, 0);
				camera.fov = Math.min(camera.fov, (float) Math.PI);
				System.out.println(camera.fov);
			}

		});

		frame.addMouseMotionListener(new MouseMotionListener() {

			@Override
			public void mouseDragged(MouseEvent e) {
				camera.yaw += (e.getX() - px) * MOUSE_SENSITIVITY;
				camera.pitch += (e.getY() - py) * MOUSE_SENSITIVITY;

				px = e.getX();
				py = e.getY();
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				px = e.getX();
				py = e.getY();
			}

		});

		while (true) {
			float speed = 0.05f;
			if (keysPressed[KeyEvent.VK_SHIFT]) {
				speed *= 10;
			}

			if (keysPressed[KeyEvent.VK_LEFT]) {
				camera.yaw -= ARROW_KEY_SENSIVITY;
			}
			if (keysPressed[KeyEvent.VK_RIGHT]) {
				camera.yaw += ARROW_KEY_SENSIVITY;
			}
			if (keysPressed[KeyEvent.VK_UP]) {
				camera.pitch -= ARROW_KEY_SENSIVITY;
			}
			if (keysPressed[KeyEvent.VK_DOWN]) {
				camera.pitch += ARROW_KEY_SENSIVITY;
			}
			if (keysPressed[KeyEvent.VK_W]) {
				camera.pos[0] += Math.sin(camera.yaw) * speed;
				camera.pos[1] -= Math.sin(camera.pitch) * speed;
				camera.pos[2] += Math.cos(camera.yaw) * speed;
			}
			if (keysPressed[KeyEvent.VK_S]) {
				camera.pos[0] -= Math.sin(camera.yaw) * speed;
				camera.pos[1] += Math.sin(camera.pitch) * speed;
				camera.pos[2] -= Math.cos(camera.yaw) * speed;
			}
			if (keysPressed[KeyEvent.VK_A]) {
				camera.pos[0] -= Math.cos(camera.yaw) * speed;
				camera.pos[2] += Math.sin(camera.yaw) * speed;
			}
			if (keysPressed[KeyEvent.VK_D]) {
				camera.pos[0] += Math.cos(camera.yaw) * speed;
				camera.pos[2] -= Math.sin(camera.yaw) * speed;
			}
			if (keysPressed[KeyEvent.VK_E]) {
				camera.pos[1] += speed;
			}
			if (keysPressed[KeyEvent.VK_Q]) {
				camera.pos[1] -= speed;
			}

			frame.repaint();

			Thread.sleep(16L);
		}
	}

}
