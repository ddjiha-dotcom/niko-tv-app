package app.nikosoft.tv;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class BootRx extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        Intent k = new Intent(c, Main.class);
        k.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        c.startActivity(k);
    }
}
