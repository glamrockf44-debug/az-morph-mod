package azrael.azmorph.client.config;

/** One complete look: body proportions, cosmetic parts and an optional local skin. */
public class Morph {
	public static final String ARMS_AUTO = "auto";
	public static final String ARMS_CLASSIC = "classic";
	public static final String ARMS_SLIM = "slim";

	public float overallScale = 1.0f;
	public float headSize = 1.0f;
	public float armLength = 1.0f;
	public float armSize = 1.0f;
	public float legLength = 1.0f;
	public float bodyWidth = 1.0f;
	public String armStyle = ARMS_AUTO;

	public boolean catEars = false;
	public int catEarsColor = 0xF2A65A;
	public boolean tail = false;
	public int tailColor = 0xF2A65A;
	public boolean wings = false;
	public int wingsColor = 0xFFFFFF;

	/** File name inside config/azmorph/skins, or null for the normal skin. */
	public String skinFile = null;

	public Morph copy() {
		Morph m = new Morph();
		m.overallScale = overallScale; m.headSize = headSize; m.armLength = armLength; m.armSize = armSize;
		m.legLength = legLength; m.bodyWidth = bodyWidth; m.armStyle = armStyle;
		m.catEars = catEars; m.catEarsColor = catEarsColor; m.tail = tail; m.tailColor = tailColor;
		m.wings = wings; m.wingsColor = wingsColor; m.skinFile = skinFile;
		return m;
	}

	/** Clamp everything into safe ranges (protects against hand-edited JSON). */
	public Morph sanitize() {
		overallScale = clamp(overallScale, 0.5f, 1.5f);
		headSize = clamp(headSize, 0.5f, 2.0f);
		armLength = clamp(armLength, 0.5f, 1.5f);
		armSize = clamp(armSize, 0.5f, 1.75f);
		legLength = clamp(legLength, 0.5f, 1.5f);
		bodyWidth = clamp(bodyWidth, 0.6f, 1.6f);
		if (!ARMS_CLASSIC.equals(armStyle) && !ARMS_SLIM.equals(armStyle)) armStyle = ARMS_AUTO;
		catEarsColor &= 0xFFFFFF; tailColor &= 0xFFFFFF; wingsColor &= 0xFFFFFF;
		if (skinFile != null && (skinFile.isBlank() || skinFile.contains("/") || skinFile.contains("\\") || skinFile.contains(".."))) skinFile = null;
		return this;
	}

	public void resetBody() {
		overallScale = headSize = armLength = armSize = legLength = bodyWidth = 1.0f;
		armStyle = ARMS_AUTO;
	}

	public boolean isDefaultBody() {
		return overallScale == 1f && headSize == 1f && armLength == 1f && armSize == 1f && legLength == 1f && bodyWidth == 1f;
	}

	private static float clamp(float v, float lo, float hi) {
		if (Float.isNaN(v)) return 1.0f;
		return Math.max(lo, Math.min(hi, v));
	}
}
