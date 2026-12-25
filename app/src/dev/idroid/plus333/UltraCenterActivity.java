package dev.idroid.plus333;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Host-side Ultra bridges: SIM, SMS, dial, 2D face, guest lock mirror and guarded Root tuning. */
public final class UltraCenterActivity extends Activity {
    private Ui ui;
    private LinearLayout body;
    private TextView telecom, phone, lock, tuning, gpuFallback;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        ui = new Ui(this);
        ScrollView scroll = new ScrollView(this);
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(ui.dp(16), ui.dp(20), ui.dp(16), ui.dp(28));
        scroll.addView(body, new ScrollView.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);

        TextView title = ui.label(body, "Ultra 主机桥接", 22, ui.textPrimary);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        ui.paragraph(body, "电话短信、拨号、2D 面容、锁屏状态与 Root 调优。原有主机 PIN、文件桥和 GPU 回退保持不变。");

        LinearLayout telecomCard = ui.card(body, "电话与短信");
        telecom = ui.label(telecomCard, "", 13, ui.textSecondary);
        telecom.setLineSpacing(0, 1.3f);
        ui.button(telecomCard, "申请电话短信权限", v -> TelecomBridge.requestPermissions(this));
        ui.button(telecomCard, "刷新 SIM 与网络摘要", v -> renderTelecom());
        phone = ui.label(telecomCard, "", 13, ui.textSecondary);
        phone.setLineSpacing(0, 1.3f);
        ui.footer(telecomCard, "iOS 的拨号请求交给本机 SIM；未授权直接呼叫时只打开安卓拨号盘。");

        LinearLayout lockCard = ui.card(body, "锁屏与面容");
        lock = ui.label(lockCard, "", 13, ui.textSecondary);
        lock.setLineSpacing(0, 1.3f);
        ui.switchRow(lockCard, "主机锁屏状态同步", "访客锁屏请求写入本机状态，不替换现有 LockScreen 与 PIN",
                UltraPrefs.hostLockSync(this), (v, on) -> {
            UltraPrefs.setHostLockSync(this, on);
            renderLock();
        });
        ui.button(lockCard, "录入 2D 面容", v -> FaceLite.enroll(this, (ok, message, score) -> toast(message)));
        ui.button(lockCard, "校验 2D 面容", v -> FaceLite.verify(this, (ok, message, score) -> toast(message)));
        ui.button(lockCard, "清除面容模板", v -> {
            FaceLite.clearTemplate(this);
            UltraPrefs.setFaceEnabled(this, false);
            renderLock();
            toast("面容模板已清除");
        });

        LinearLayout tuningCard = ui.card(body, "Root 调优");
        tuning = ui.label(tuningCard, "", 13, ui.textSecondary);
        tuning.setLineSpacing(0, 1.3f);
        ui.button(tuningCard, "应用受守卫 Root 调优", v -> UltraTuning.applyAsync(this, this::renderTuning));
        ui.footer(tuningCard, "没有 su 时只记录未授权状态，不修改 governor、进程优先级或系统动画。");

        LinearLayout gpuCard = ui.card(body, "GPU 失败回退");
        gpuFallback = ui.label(gpuCard, "", 13, ui.textSecondary);
        gpuFallback.setLineSpacing(0, 1.3f);
        ui.footer(gpuCard, "硬件 Vulkan、Mesa 驱动和 SwiftShader 全部失败后，本次启动允许 CPU 合成。");
    }

    @Override protected void onResume() {
        super.onResume();
        renderTelecom();
        renderLock();
        renderTuning();
        renderGpu();
    }

    private void renderTelecom() {
        telecom.setText(TelecomBridge.summary(this));
        phone.setText("拨号桥：" + PhoneBridge.status(this));
    }

    private void renderLock() {
        lock.setText(UltraLockStore.describe(this) + "\n" + FaceLite.summary(this));
    }

    private void renderTuning() {
        tuning.setText(UltraTuning.status(this));
    }

    private void renderGpu() {
        gpuFallback.setText("本次 GPU 主机失败：" + Gpu.lastHostStartupFailed()
                + " · 允许本次 CPU 合成：" + Gpu.cpuBootAllowed(this, Kernel.home(this)));
    }

    private void toast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
        renderLock();
    }
}
