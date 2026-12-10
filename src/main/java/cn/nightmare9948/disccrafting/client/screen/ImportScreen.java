package cn.nightmare9948.disccrafting.client.screen;

import cn.nightmare9948.disccrafting.DiscCrafting;
import cn.nightmare9948.disccrafting.Lang;
import cn.nightmare9948.disccrafting.client.Settings;
import cn.nightmare9948.disccrafting.client.audio.AudioImporter;
import cn.nightmare9948.disccrafting.client.audio.Track;
import cn.nightmare9948.disccrafting.client.audio.TrackStore;
import cn.nightmare9948.disccrafting.client.gui.Gui;
import cn.nightmare9948.disccrafting.client.gui.SelectableList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 唱片工艺主界面：导入音频（也能直接把文件拖进窗口）、选音质、选曲目、进入唱片制作。
 * 导入只留一个按钮，点它就弹系统自带的选文件窗口；打不开就把原因写清楚。
 */
public class ImportScreen extends Screen {
    private static final int PANEL_W = 380;
    private static final int PANEL_H = 240;

    private final List<Track> tracks = new ArrayList<>();
    private int left;
    private int top;
    private int selected = -1;
    private volatile String status = "";
    private boolean importing;

    public ImportScreen() {
        super(Lang.t("screen.disc_crafting.main"));
    }

    @Override
    protected void init() {
        this.tracks.clear();
        this.tracks.addAll(TrackStore.all());
        if (this.selected >= this.tracks.size()) {
            this.selected = this.tracks.isEmpty() ? -1 : this.tracks.size() - 1;
        }
        this.left = Math.max(6, (this.width - PANEL_W) / 2);
        this.top = Math.max(6, (this.height - PANEL_H) / 2);

        this.addRenderableWidget(Button.builder(Lang.t("button.disc_crafting.import"),
                button -> openFilePicker())
            .bounds(this.left + 14, this.top + 30, 140, 20).build());

        this.addRenderableWidget(Button.builder(qualityText(), button -> {
            Settings.cycleQuality();
            button.setMessage(qualityText());
            this.status = Lang.text("message.disc_crafting.quality_set",
                Lang.text("quality.disc_crafting." + Settings.qualityName()),
                Lang.text(Settings.qualityDetailKey()));
        }).bounds(this.left + 14, this.top + 54, 170, 20).build());

        // 语言 / 音量这些设置从这里也能进（装了模组菜单的话在模组菜单里也有入口）
        this.addRenderableWidget(Button.builder(Lang.t("button.disc_crafting.settings"),
                button -> this.minecraft.gui.setScreen(new ConfigScreen(this)))
            .bounds(this.left + 14, this.top + PANEL_H - 28, 90, 20).build());

        // 曲目库：能上下滚动的列表。曲目多了用滚轮看，不再只显示前四首
        this.addRenderableWidget(new SelectableList(this.left + 200, this.top + 30, 166, 100,
            new SelectableList.Model() {
                @Override
                public int size() {
                    return tracks.size();
                }

                @Override
                public String label(int index) {
                    Track track = tracks.get(index);
                    String prefix = index == selected ? "▶ " : "  ";
                    return prefix + track.title + "  " + track.lengthText();
                }

                @Override
                public boolean playing(int index) {
                    return index == selected;
                }
            }, index -> this.selected = index));

        this.addRenderableWidget(Button.builder(Lang.t("button.disc_crafting.make"),
                button -> openStudio())
            .bounds(this.left + 200, this.top + 146, 166, 20).build());
        this.addRenderableWidget(Button.builder(Lang.t("button.disc_crafting.done"),
                button -> this.onClose())
            .bounds(this.left + PANEL_W / 2 - 50 + 30, this.top + PANEL_H - 28, 100, 20).build());
    }

    private static Component qualityText() {
        // 参数用纯字符串：Lang 内部走 String.format，塞 Component 进去会变成对象地址
        return Lang.t("button.disc_crafting.quality",
            Lang.text("quality.disc_crafting." + Settings.qualityName()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);
        Gui.panel(graphics, this.left, this.top, PANEL_W, PANEL_H);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title,
            this.left + PANEL_W / 2, this.top + 10, 0xFFFFFFFF);
        graphics.text(this.font, Lang.t("gui.disc_crafting.library"),
            this.left + 200, this.top + 18, 0xFFB7B7C8);
        graphics.text(this.font,
            Lang.t("label.disc_crafting.quality_detail", Lang.text(Settings.qualityDetailKey())),
            this.left + 14, this.top + 78, 0xFF9A9AAC);

        int line = this.top + 94;
        graphics.textWithWordWrap(this.font, Lang.t("hint.disc_crafting.import"),
            this.left + 14, line, 174, 0xFF8A8A9A);

        if (this.tracks.isEmpty()) {
            graphics.text(this.font, Lang.t("hint.disc_crafting.empty"),
                this.left + 200, this.top + 60, 0xFF9A9AAC);
        }

        String selectedName = this.selected >= 0 && this.selected < this.tracks.size()
            ? this.tracks.get(this.selected).title : "-";
        graphics.text(this.font,
            Lang.t("label.disc_crafting.selected").copy().append(Component.literal(selectedName)),
            this.left + 200, this.top + 132, 0xFFB7B7C8);

        int statusLine = this.top + 168;
        if (!this.status.isEmpty()) {
            graphics.textWithWordWrap(this.font, Component.literal(this.status), this.left + 14, statusLine, PANEL_W - 28, 0xFFE8E8A0);
        }
        if (this.importing) {
            graphics.text(this.font,
                Lang.t("hint.disc_crafting.working").withStyle(ChatFormatting.YELLOW),
                this.left + 14, this.top + 196, 0xFFFFD24A);
        }
    }

    @Override
    public void onFilesDrop(List<Path> paths) {
        for (Path path : paths) {
            if (AudioImporter.looksLikeAudio(path)) {
                startImport(path);
                return;
            }
        }
        this.status = Lang.text("message.disc_crafting.dragged_not_audio");
    }

    private void openStudio() {
        if (this.selected < 0 || this.selected >= this.tracks.size()) {
            this.status = Lang.text("message.disc_crafting.select_track_first");
            return;
        }
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(new StudioScreen(this.tracks.get(this.selected)));
        }
    }

    /** 弹出系统自带的选文件小窗口（和光影模组“从文件导入配置”是同一个东西）。 */
    private void openFilePicker() {
        if (this.minecraft == null) {
            return;
        }
        if (NativeFilePicker.isOpen()) {
            return;
        }
        this.status = Lang.text("message.disc_crafting.picker_opening");
        try {
            NativeFilePicker.open(this::startImport, this::pickerFailed,
                () -> this.status = Lang.text("message.disc_crafting.picker_cancelled"));
        } catch (Throwable throwable) {
            DiscCrafting.LOGGER.warn("调用系统文件选择框失败", throwable);
            pickerFailed(NativeFilePicker.FAIL_UNKNOWN, throwable.getClass().getSimpleName());
        }
    }

    /** 打不开系统窗口时，把原因说清楚，并提示还能拖文件进来。 */
    private void pickerFailed(String code, String detail) {
        String key = switch (code) {
            case NativeFilePicker.FAIL_HEADLESS -> "message.disc_crafting.picker_headless";
            case NativeFilePicker.FAIL_NO_TOOL -> "message.disc_crafting.picker_no_tool";
            default -> "message.disc_crafting.picker_failed";
        };
        String reason = detail == null || detail.isEmpty() ? "-" : detail;
        this.status = Lang.text(key, reason);
        DiscCrafting.LOGGER.warn("系统选文件窗口打不开（{}）：{}", code, reason);
    }

    public void startImport(Path path) {
        if (this.importing) {
            return;
        }
        this.importing = true;
        this.status = Lang.text("message.disc_crafting.importing", String.valueOf(path.getFileName()));
        Thread thread = new Thread(() -> {
            boolean ok = false;
            String message;
            try {
                Track track = AudioImporter.importFile(path);
                ok = true;
                message = Lang.text("message.disc_crafting.imported", track.title, track.lengthText());
            } catch (Throwable t) {
                message = Lang.text("message.disc_crafting.import_failed", friendly(t));
                DiscCrafting.LOGGER.warn("导入音频失败: {}", path, t);
            }
            final String finalMessage = message;
            final boolean success = ok;
            Minecraft.getInstance().execute(() -> {
                this.importing = false;
                this.status = finalMessage;
                if (success) {
                    this.selected = 0;
                    if (Minecraft.getInstance().gui.screen() == this) {
                        this.rebuildWidgets();
                    }
                }
            });
        }, "disc-crafting-import");
        thread.setDaemon(true);
        thread.start();
    }

    private static String friendly(Throwable throwable) {
        String message = throwable.getMessage();
        if (message == null || message.isEmpty()) {
            return throwable.getClass().getSimpleName();
        }
        return message.length() > 60 ? message.substring(0, 60) : message;
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
