package com.dang.dragonboy.giao_dien_ngoai;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import com.dang.dragonboy.he_thong.Main;
import com.dang.dragonboy.hien_thi.QuanLyCamera;

public class ManHinhKhoiDong implements Screen {
    private Main game;
    // Logo vẽ theo kích thước pixel gốc của texture, định vị theo Gdx.graphics.getWidth/getHeight
    // thật của thiết bị — trên điện thoại có mật độ điểm ảnh cao hơn PC (1020x610) nhiều thì logo
    // sẽ trông rất nhỏ. Dùng viewport ảo cố định để phóng to đúng tỉ lệ như trên PC.
    private final QuanLyCamera camManager = new QuanLyCamera();
    private Texture logogame, logoptit1, logoptit2, logochu1, logochu2, nen;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font, fontTo;
    private float thoiGian = 0f;

    // ── Text cycling ──
    private float textTimer = 0f;
    private int textIndex = 0;
    private float textAlpha = 1f;
    private boolean fadingOut = false;
    private static final float SHOW_TIME = 2.5f;   // giữ text bao lâu
    private static final float FADE_TIME = 0.4f;   // thời gian fade
    private static final String[] TIPS = {
        "Dragon Boy - Game nhập vai thế giới ảo",
        "Trang bị hiếm không tự đến - hãy kiên nhẫn và cày cuốc!",
        "PK sòng phẳng, chơi đẹp - đó mới là cao thủ thực sự.",
        "Chơi game quá 180 phút có thể ảnh hưởng đến sức khỏe.",
        "Khám phá hàng trăm quái vật và kỹ năng độc đáo!",
        "Giao dịch vật phẩm - cùng nhau mở ra một thế giới mới!",
        "Hãy nghỉ ngơi 10 phút sau mỗi giờ chơi.",
        "Cập nhật thường xuyên để có trải nghiệm tốt nhất.",
    };

    public ManHinhKhoiDong(Main game) {
        this.game = game;
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font/fontchinh.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        // Bật lọc Linear thay vì Nearest (mặc định) — chữ FreeType generate ở kích thước cố định
        // rồi bị phóng to theo viewport ảo trên điện thoại (tỉ lệ luôn > 1x), Nearest filter làm chữ
        // vỡ nét/răng cưa khi phóng to, Linear cho chữ mượt hơn nhiều.
        param.minFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        param.magFilter = com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;
        param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "ăậâấốỐđêôơưáàảãạéèẻẽẹíìịóòỏõọúùủũụĂÂĐÊÔƠƯÁÀẢÃẠÉÈẺẼẸÍÌỊÓÒỎÕỌÚÙỦŨỤ ớ ồ ầ ể ộ ứ ỹ ệ ợ ặ ề ở ự ỷ ị ổ ế ờ ử ắ ỉ ẩ , ỡ ẫ ễ ằ ừ — ẳ ữ ỗ ằ ễ ỗ ừ ẵ ê : ĩ ≤";
        param.size = 18;
        font = generator.generateFont(param);
        param.size = 22;
        fontTo = generator.generateFont(param);
        generator.dispose();
    }

    @Override
    public void show() {
        logogame  = new Texture("hud/giaodienngoai/chung/logogame.png");
        logoptit1 = new Texture("hud/giaodienngoai/chung/logoptit1.png");
        logoptit2 = new Texture("hud/giaodienngoai/chung/logoptit2.png");
        logochu1  = new Texture("hud/giaodienngoai/chung/logochu1.png");
        logochu2  = new Texture("hud/giaodienngoai/chung/logochu2.png");
        nen       = new Texture("hud/giaodienngoai/chung/nen.png");
    }

    @Override
    public void render(float delta) {
        thoiGian += delta;

        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // ── Vẽ logo fade-in ──────────────────────────────────────────
        float alpha = (thoiGian <= 0.8f) ? 1 - (0.8f - thoiGian) / 0.8f : 1f;
        batch.setProjectionMatrix(camManager.uiCamera.combined);
        batch.begin();
        float scaledWidth  = logogame.getWidth();
        float scaledHeight = logogame.getHeight();
        float x = (QuanLyCamera.VIRTUAL_WIDTH  - scaledWidth)  / 2f;
        float y = (QuanLyCamera.VIRTUAL_HEIGHT - scaledHeight) / 2f;
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(logogame, x, y, scaledWidth, scaledHeight);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();

        if (thoiGian > 3f) {
            game.setScreen(new ManHinhSplash(game));
        }
    }

    @Override public void resize(int width, int height) {
        camManager.resize(width, height);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        logogame.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        logoptit1.dispose();
        logoptit2.dispose();
        logochu1.dispose();
        logochu2.dispose();
        nen.dispose();
    }

}
