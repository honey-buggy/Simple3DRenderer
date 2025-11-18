package renderer3d;

import java.util.ArrayList;

public class Mesh {
	public ArrayList<float[]> vertices = new ArrayList<>();
	public ArrayList<Face> faces = new ArrayList<>();

	public Mesh() {
	}

	public static class Face {
		public int[] v = new int[3];
		public int color;

		Face(int a, int b, int c, int color) {
			this.v[0] = a;
			this.v[1] = b;
			this.v[2] = c;
			this.color = color;
		}
	}

}
