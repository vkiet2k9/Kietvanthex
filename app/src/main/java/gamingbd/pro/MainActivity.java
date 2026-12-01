package gamingbd.pro;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import static gamingbd.pro.Native.*;

public class MainActivity extends AppCompatActivity {

    static {
        System.loadLibrary("Client");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d("Kiệt Vanthex", "Đang khởi chạy menu...");
        Log.d("Kiệt Vanthex", Build.CPU_ABI);

        // Bỏ qua hàm check Root thật để chạy mượt trên môi trường ảo/Shizuku
        // GetSuperUserPermission(this); 
        
        // Bỏ qua hàm tắt SELinux vì Shizuku không cho phép ghi trực tiếp
        // Utils.disableSeLinux(getApplicationContext());

        StartFloating(this);
        finish();
    }

    public static void StartFloating(Context context) {
        if ( Build.VERSION.SDK_INT <  23 || Settings.canDrawOverlays(context)) {
            context.startService(new Intent(context, FloatingViewService.class));
        } else {
            context.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + context.getPackageName())));
            Process.killProcess(Process.myPid());
        }
    }
}
