package renderer3d;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import renderer3d.Mesh.Face;

public class Camera {
	public final Mesh mesh;

	public Camera(Mesh mesh) {
		this.mesh = mesh;
	}

	public final float[] pos = new float[3];
	public float yaw = 0;
	public float pitch = 0;
	public float fov = (float) (Math.PI * 0.5f);
	public float clipDist = 0.1f;

	public Image generateImage(int screenWidth, int screenHeight, int backgroundColor) {

		float f = 1f / (float) Math.tan(fov * 0.5f);

		int[][] pixels = new int[screenWidth][screenHeight];
		float[][] depths = new float[screenWidth][screenHeight];

		for (int x = 0; x < screenWidth; x++) {
			for (int y = 0; y < screenHeight; y++) {
				depths[x][y] = Float.POSITIVE_INFINITY;
				pixels[x][y] = backgroundColor;
			}
		}

		for (Face face : mesh.faces) {
			float[] v0 = toCameraSpace(mesh.vertices.get(face.v[0]));
			float[] v1 = toCameraSpace(mesh.vertices.get(face.v[1]));
			float[] v2 = toCameraSpace(mesh.vertices.get(face.v[2]));

			List<float[][]> clipped = clipTriangleAgainstNear(v0, v1, v2, clipDist);

			for (float[][] triCam : clipped) {
				float[] cv0 = triCam[0];
				float[] cv1 = triCam[1];
				float[] cv2 = triCam[2];

				float nx0 = (cv0[0] * f) / cv0[2];
				float ny0 = (cv0[1] * f) / cv0[2];
				float sx0 = (nx0 * 0.5f + 0.5f) * screenWidth;
				float sy0 = (1f - (ny0 * 0.5f + 0.5f)) * screenHeight;

				float nx1 = (cv1[0] * f) / cv1[2];
				float ny1 = (cv1[1] * f) / cv1[2];
				float sx1 = (nx1 * 0.5f + 0.5f) * screenWidth;
				float sy1 = (1f - (ny1 * 0.5f + 0.5f)) * screenHeight;

				float nx2 = (cv2[0] * f) / cv2[2];
				float ny2 = (cv2[1] * f) / cv2[2];
				float sx2 = (nx2 * 0.5f + 0.5f) * screenWidth;
				float sy2 = (1f - (ny2 * 0.5f + 0.5f)) * screenHeight;

				int minX = (int) Math.max(0, Math.floor(Math.min(sx0, Math.min(sx1, sx2))));
				int maxX = (int) Math.min(screenWidth - 1, Math.ceil(Math.max(sx0, Math.max(sx1, sx2))));
				int minY = (int) Math.max(0, Math.floor(Math.min(sy0, Math.min(sy1, sy2))));
				int maxY = (int) Math.min(screenHeight - 1, Math.ceil(Math.max(sy0, Math.max(sy1, sy2))));

				float denom = (sy1 - sy2) * (sx0 - sx2) + (sx2 - sx1) * (sy0 - sy2);
				if (Math.abs(denom) < 1e-6f) {
					continue;
				}

				float iz0 = 1f / cv0[2];
				float iz1 = 1f / cv1[2];
				float iz2 = 1f / cv2[2];

				for (int x = minX; x <= maxX; x++) {
					for (int y = minY; y <= maxY; y++) {

						float w1 = ((sy1 - sy2) * (x - sx2) + (sx2 - sx1) * (y - sy2)) / denom;
						float w2 = ((sy2 - sy0) * (x - sx2) + (sx0 - sx2) * (y - sy2)) / denom;
						float w3 = 1f - w1 - w2;

						if (w1 < 0f || w2 < 0f || w3 < 0f)
							continue;

						float iz = w1 * iz0 + w2 * iz1 + w3 * iz2;
						if (iz <= 0f)
							continue;

						float depth = 1f / iz;

						if (depth < depths[x][y]) {
							depths[x][y] = depth;
							pixels[x][y] = face.color;
						}
					}
				}
			}
		}

		BufferedImage img = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
		for (int x = 0; x < screenWidth; x++) {
			for (int y = 0; y < screenHeight; y++) {
				img.setRGB(x, y, pixels[x][y]);
			}
		}

		return img;
	}

	private List<float[][]> clipTriangleAgainstNear(float[] a, float[] b, float[] c, float near) {
		List<float[]> inVerts = new ArrayList<>();
		inVerts.add(a);
		inVerts.add(b);
		inVerts.add(c);

		List<float[]> outVerts = new ArrayList<>();

		for (int i = 0; i < 3; i++) {
			float[] v0 = inVerts.get(i);
			float[] v1 = inVerts.get((i + 1) % 3);

			boolean inside0 = v0[2] >= near;
			boolean inside1 = v1[2] >= near;

			if (inside0 && inside1) {
				outVerts.add(v1);
			} else if (inside0 && !inside1) {
				float[] inter = intersectNear(v0, v1, near);
				outVerts.add(inter);
			} else if (!inside0 && inside1) {
				float[] inter = intersectNear(v0, v1, near);
				outVerts.add(inter);
				outVerts.add(v1);
			}
		}

		List<float[][]> result = new ArrayList<>();
		if (outVerts.size() < 3) {
			return result;
		} else if (outVerts.size() == 3) {
			result.add(new float[][] { outVerts.get(0), outVerts.get(1), outVerts.get(2) });
			return result;
		} else if (outVerts.size() == 4) {
			result.add(new float[][] { outVerts.get(0), outVerts.get(1), outVerts.get(2) });
			result.add(new float[][] { outVerts.get(0), outVerts.get(2), outVerts.get(3) });
			return result;
		} else {
			for (int i = 1; i < outVerts.size() - 1; i++) {
				result.add(new float[][] { outVerts.get(0), outVerts.get(i), outVerts.get(i + 1) });
			}
			return result;
		}
	}

	private float[] intersectNear(float[] a, float[] b, float near) {
		float dz = b[2] - a[2];
		if (Math.abs(dz) < 1e-6f) {
			return new float[] { (a[0] + b[0]) * 0.5f, (a[1] + b[1]) * 0.5f, near };
		}
		float t = (near - a[2]) / dz;
		float x = a[0] + t * (b[0] - a[0]);
		float y = a[1] + t * (b[1] - a[1]);
		float z = near;
		return new float[] { x, y, z };
	}

	private float[] toCameraSpace(float[] vertex) {
		float x = vertex[0] - pos[0];
		float y = vertex[1] - pos[1];
		float z = vertex[2] - pos[2];

		float sinYaw = (float) Math.sin(-yaw);
		float cosYaw = (float) Math.cos(-yaw);

		float x0 = x * cosYaw + z * sinYaw;
		float z0 = -x * sinYaw + z * cosYaw;
		float y0 = y;

		float sinPitch = (float) Math.sin(-pitch);
		float cosPitch = (float) Math.cos(-pitch);

		float y1 = y0 * cosPitch - z0 * sinPitch;
		float z1 = y0 * sinPitch + z0 * cosPitch;
		float x1 = x0;

		return new float[] { x1, y1, z1 };
	}
}
