package gamingbd.pro;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import static android.view.ViewGroup.LayoutParams.*;
import static gamingbd.pro.Native.*;

public class FloatingViewService extends Service{

    public WindowManager    EspWindow;
    public ESP              esp;
    public WindowManager    Window;
    public FrameLayout      MainFrame;
    public RelativeLayout   MainLayout;
    public RelativeLayout   collapsedView;
    public LinearLayout     expandedView;
    public ImageView        Icon;
    public TextView         Title;
    public ScrollView       Menu;
    public RelativeLayout   Buttons;
    public LinearLayout     Features;
    public Button           InjectButton, CloseButton;
    public WindowManager.LayoutParams LayoutParameters;
    public String iconString = IconNative();
    public boolean WidgetsAddedInMenu = false;

    public static class FeatureMappedWithInteger{
        public static final int AIMBOT          =  1;
        public static final int AIM_FOV         =  2;
        public static final int AIM_DISTANCE    =  3;
        public static final int ESP             =  4;
        public static final int JUMP_HEIGHT     =  5;
        public static final int NO_RECOIL       =  6;
        public static final int SPEED_TIME      =  7;
        public static final int DYNAMIC_SPEED   =  8;
    };

    @Override
    public void onCreate() {
        super.onCreate();
        esp = new ESP(this);
        EspWindow = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        DrawCanvas();
        StartFloat();
    }

    private void DrawCanvas() {
        WindowManager.LayoutParams EspLayoutParameters = new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, getLayoutType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
        EspLayoutParameters.gravity = Gravity.TOP | Gravity.START;
        EspLayoutParameters.x       = 0;
        EspLayoutParameters.y       = 100;
        EspWindow.addView(esp, EspLayoutParameters);
    }

    private int getLayoutType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return  WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return  WindowManager.LayoutParams.TYPE_PHONE;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return  WindowManager.LayoutParams.TYPE_TOAST;
        } else {
            return  WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
        }
    }

    private void StartFloat() {
        MainFrame = new FrameLayout(this);
        MainFrame.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        MainLayout = (new RelativeLayout(this));
        MainLayout.setLayoutParams(new FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));

        collapsedView = new RelativeLayout(this);
        collapsedView.setLayoutParams(new RelativeLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        collapsedView.setVisibility(View.VISIBLE);

        Icon = new ImageView(this);
        Icon.setLayoutParams(new RelativeLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        int applyDimension = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (float) 50, getResources().getDisplayMetrics());
        Icon.getLayoutParams().height = applyDimension;
        Icon.getLayoutParams().width  = applyDimension;
        Icon.setScaleType(ImageView.ScaleType.FIT_XY);
        byte[] decode = Base64.decode( iconString, 0);
        Icon.setImageBitmap(BitmapFactory.decodeByteArray(decode, 0, decode.length));

        Icon.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                collapsedView.setVisibility(View.GONE);
                expandedView.setVisibility(View.VISIBLE);
            }
        });

        expandedView = new LinearLayout(this);
        expandedView.setVisibility(View.GONE);
        expandedView.setOrientation(LinearLayout.VERTICAL);
        expandedView.setLayoutParams(new LinearLayout.LayoutParams(pixelToDp(400), WRAP_CONTENT));

        Title = new TextView(this);
        Title.setText("Kiệt Vanthex"); // ĐÃ ĐỔI TÊN TẠI ĐÂY
        Title.setTextColor(Color.parseColor("#00FFCC")); // Màu xanh Neon
        Title.setTextSize(20);
        Title.setGravity(Gravity.CENTER);
        Title.setTypeface(null, Typeface.BOLD);
        Title.setPadding(0, 15, 0, 15);
        Title.setBackgroundColor(Color.parseColor("#1A1A1A")); // Nền đen xám

        Menu = new ScrollView(this);
        Menu.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, pixelToDp(200)));
        Menu.setPadding(pixelToDp(5), pixelToDp(5), pixelToDp(5), pixelToDp(5));
        Menu.setBackgroundColor(Color.BLACK);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.BLACK);
        gradientDrawable.setCornerRadius(0);
        gradientDrawable.setAlpha(128);
        Menu.setBackground(gradientDrawable);

        Features = new LinearLayout(this);
        Features.setLayoutParams(new LinearLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        Features.setPadding(0, 10,0,10);
        Features.setOrientation(LinearLayout.VERTICAL);

        Buttons = new RelativeLayout(this);
        Buttons.setPadding(5, 15, 5, 15);
        Buttons.setLayoutParams(new RelativeLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        Buttons.setVerticalGravity(Gravity.CENTER);
        Buttons.setBackgroundColor(Color.parseColor("#1A1A1A"));

        InjectButton = new Button(this);
        InjectButton.setText("Bật Menu"); // ĐÃ ĐỔI TÊN NÚT
        InjectButton.setAllCaps(false);
        InjectButton.setTextColor(Color.parseColor("#00FFCC"));
        InjectButton.setTypeface(null, Typeface.BOLD);
        InjectButton.setTextSize(14);
        InjectButton.setLayoutParams(new RelativeLayout.LayoutParams(WRAP_CONTENT, pixelToDp(40)));

        GradientDrawable injectGradient = new GradientDrawable();
        injectGradient.setColor(Color.parseColor("#1A1A1A"));
        injectGradient.setCornerRadius(100);
        injectGradient.setStroke(2, Color.parseColor("#00FFCC")); // Viền Neon
        InjectButton.setBackground(injectGradient);

        InjectButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                boolean injected = Utils.inject(getApplicationContext());
                if ( injected ){
                    if ( !WidgetsAddedInMenu ){
                        WidgetsAddedInMenu = true;
                        AddFeaturesInMenu();
                        InjectButton.setVisibility(View.INVISIBLE);
                    }
                }
            }
        });

        CloseButton = new Button(this);
        CloseButton.setText("Đóng"); // ĐÃ ĐỔI TÊN NÚT
        CloseButton.setAllCaps(false);
        CloseButton.setTextColor(Color.WHITE);
        CloseButton.setTypeface(null, Typeface.BOLD);
        CloseButton.setTextSize(14);

        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(WRAP_CONTENT, pixelToDp(40));
        layoutParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        CloseButton.setLayoutParams(layoutParams);

        GradientDrawable closeGradient = new GradientDrawable();
        closeGradient.setColor(Color.parseColor("#D4403A"));
        closeGradient.setCornerRadius(100);
        CloseButton.setBackground(closeGradient);

        CloseButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                collapsedView.setVisibility(View.VISIBLE);
                expandedView.setVisibility(View.GONE);
            }
        });

        MainFrame.addView(MainLayout);
        MainLayout.addView(collapsedView);
        MainLayout.addView(expandedView);
        collapsedView.addView(Icon);
        expandedView.addView(Title);
        expandedView.addView(Menu);
        expandedView.addView(Buttons);
        Menu.addView(Features);
        Buttons.addView(InjectButton);
        Buttons.addView(CloseButton);

        Window = (WindowManager) getSystemService(WINDOW_SERVICE);
        LayoutParameters = new WindowManager.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? 2038 : 2002, 8, -3);
        LayoutParameters.gravity = Gravity.TOP | Gravity.LEFT;
        LayoutParameters.x = 0;
        LayoutParameters.y = 100;
        Window.addView(MainFrame, LayoutParameters);
        MainFrame.setOnTouchListener(onTouchListener());
        Icon.setOnTouchListener(onTouchListener());
    }

    private void AddFeaturesInMenu() {
        addSwitch("Aimbot", new InterfaceBool() {
            public void OnWrite(Switch aSwitch, boolean isChecked) {
                UpdateFeatureNative( FeatureMappedWithInteger.AIMBOT, (isChecked? 1:0)  );
                if ( isChecked )    aSwitch.setTextColor(Color.WHITE);
                else                aSwitch.setTextColor(Color.GRAY);
            }
        });

        addSeekbar("Aim Fov: ", 0, 360, 360, new InterfaceInt() {
            public void OnWrite( TextView seekBarTopText, int seekBarValue) {
                UpdateFeatureNative(FeatureMappedWithInteger.AIM_FOV, seekBarValue);
                seekBarTopText.setText("Aim Fov: "+seekBarValue+" degree");
                if ( seekBarValue == 0 ){ seekBarTopText.setText("Aim Fov: Default"); seekBarTopText.setTextColor(Color.GRAY); return; }
                seekBarTopText.setTextColor(Color.WHITE);
            }
        });

        addSeekbar("Aim Distance: ", 0, 180, 180, new InterfaceInt() {
            public void OnWrite( TextView seekBarTopText, int seekBarValue) {
                UpdateFeatureNative(FeatureMappedWithInteger.AIM_DISTANCE, seekBarValue);
                seekBarTopText.setText("Aim Distance: "+seekBarValue+" m");
                if ( seekBarValue == 0 ){ seekBarTopText.setText("Aim Distance: Default"); seekBarTopText.setTextColor(Color.GRAY); return; }
                seekBarTopText.setTextColor(Color.WHITE);
            }
        });

        addSwitch("ESP", new InterfaceBool() {
            public void OnWrite(Switch aSwitch, boolean isChecked) {
                UpdateFeatureNative( FeatureMappedWithInteger.ESP, (isChecked? 1:0)  );
                if ( isChecked )    aSwitch.setTextColor(Color.WHITE);
                else                aSwitch.setTextColor(Color.GRAY);
            }
        });

        addSeekbar("Jump Height", 0, 4, 0, new InterfaceInt() {
            public void OnWrite( TextView seekBarTopText, int seekBarValue) {
                UpdateFeatureNative(FeatureMappedWithInteger.JUMP_HEIGHT, seekBarValue);
                seekBarTopText.setText("Jump Height: "+seekBarValue);
                if ( seekBarValue == 0 ){ seekBarTopText.setText("Jump Height: OFF"); seekBarTopText.setTextColor(Color.GRAY); return; }
                seekBarTopText.setTextColor(Color.WHITE);
            }
        });

        addSeekbar("Speed Time", 0, 100, 0, new InterfaceInt() {
            public void OnWrite( TextView seekBarTopText, int seekBarValue) {
                UpdateFeatureNative(FeatureMappedWithInteger.SPEED_TIME, seekBarValue);
                seekBarTopText.setText("Speed Time: "+seekBarValue+"x");
                if ( seekBarValue == 0 ){ seekBarTopText.setText("Speed Time: OFF"); seekBarTopText.setTextColor(Color.GRAY); return; }
                seekBarTopText.setTextColor(Color.WHITE);
            }
        });
    }

    public void addSwitch(String switchName, InterfaceBool interfaceBool) {
        final Switch aSwitch = new Switch(this);
        aSwitch.setText(switchName);
        aSwitch.setTextSize(17);
        aSwitch.setTextColor(Color.GRAY);
        aSwitch.setTypeface(null, Typeface.BOLD);
        aSwitch.setPadding(30, 10, 25, 10);

        aSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                interfaceBool.OnWrite( aSwitch, isChecked);
            }
        });
        Features.addView(aSwitch);
    }
    public interface InterfaceBool { void OnWrite(Switch aSwitch, boolean isChecked); }

    private void addSeekbar(String seekBarName, int min, int max, int initialSeekValue,  InterfaceInt interInt) {
        TextView seekBarTopText = new TextView(this);
        seekBarTopText.setText(seekBarName + " : OFF");
        seekBarTopText.setTextSize(16);
        seekBarTopText.setTypeface(null, Typeface.BOLD);
        seekBarTopText.setTextColor(Color.GRAY);
        seekBarTopText.setPadding(25, 20, 25, 20);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(max);
        seekBar.setProgress(initialSeekValue);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onStartTrackingTouch( SeekBar seekBar) {}
            public void onStopTrackingTouch( SeekBar seekBar) {}
            public void onProgressChanged( SeekBar seekBar, int i, boolean z) {
                seekBar.setProgress(i);
                interInt.OnWrite( seekBarTopText, i);
            }
        });
        if ( seekBarName.contains("Aim Fov:") || seekBarName.contains("Aim Distance:") ){
            seekBarTopText.setText(seekBarName + ""+initialSeekValue);
        }
        Features.addView(seekBarTopText);
        Features.addView(seekBar);
    }
    private interface InterfaceInt { void OnWrite( TextView seekBarTopText, int seekBarValue); }

    public View.OnTouchListener onTouchListener() {
        return new View.OnTouchListener() {
            final View collapsedView    = FloatingViewService.this.collapsedView;
            final View expandedView     = FloatingViewService.this.expandedView;
            float   initialTouchX;
            float   initialTouchY;
            int     initialX;
            int     initialY;
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX        = LayoutParameters.x;
                        initialY        = LayoutParameters.y;
                        initialTouchX   = motionEvent.getRawX();
                        initialTouchY   = motionEvent.getRawY();
                        return true;
                    case MotionEvent.ACTION_UP:
                        int rawX = (int) (motionEvent.getRawX() - initialTouchX);
                        int rawY = (int) (motionEvent.getRawY() - initialTouchY);
                        if ( rawX < 10 && rawY < 10 && isViewCollapsed() ){
                            try {
                                collapsedView.setVisibility(View.GONE);
                                expandedView.setVisibility(View.VISIBLE);
                            } catch (Exception e) { e.printStackTrace(); }
                        }
                        GradientDrawable gradientDrawable = new GradientDrawable();
                        gradientDrawable.setColor(Color.BLACK);
                        gradientDrawable.setAlpha(200);
                        Menu.setBackground(gradientDrawable);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        LayoutParameters.x = initialX + ((int) (motionEvent.getRawX() - initialTouchX));
                        LayoutParameters.y = initialY + ((int) (motionEvent.getRawY() - initialTouchY));
                        Window.updateViewLayout(MainFrame, LayoutParameters);
                        GradientDrawable dragGradient = new GradientDrawable();
                        dragGradient.setColor(Color.BLACK);
                        dragGradient.setAlpha(100);
                        Menu.setBackground(dragGradient);
                        return true;
                    default:
                        return false;
                }
            }
        };
    }

    public boolean isViewCollapsed() {
        return MainFrame == null || collapsedView.getVisibility() == View.VISIBLE;
    }

    public int pixelToDp(int i) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (float) i, getResources().getDisplayMetrics());
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
