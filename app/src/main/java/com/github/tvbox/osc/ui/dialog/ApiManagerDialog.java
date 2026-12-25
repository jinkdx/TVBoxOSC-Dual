package com.github.tvbox.osc.ui.dialog;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.tvbox.osc.R;
import com.github.tvbox.osc.util.DefaultConfig;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.HistoryHelper;
import com.orhanobut.hawk.Hawk;

import java.util.ArrayList;

/**
 * 手机竖屏版：手动添加/管理采集接口（如 api.php/provide/vod）与 TVBox 配置地址。
 * 不内置任何源，全部由用户手动添加与切换。
 */
public class ApiManagerDialog extends BaseDialog {
    public interface OnApiChangeListener {
        void onChanged(String api);
    }

    private OnApiChangeListener listener;
    private TextView tvCurrent;
    private EditText input;
    private LinearLayout listContainer;

    public ApiManagerDialog(Context context) {
        super(context);
        setContentView(R.layout.dialog_api_manager);
        tvCurrent = findViewById(R.id.apiMgrCurrent);
        input = findViewById(R.id.apiMgrInput);
        listContainer = findViewById(R.id.apiMgrList);
        refresh();

        findViewById(R.id.apiMgrAdd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String api = input.getText().toString().trim();
                if (api.isEmpty()) {
                    Toast.makeText(getContext(), "请先粘贴接口地址", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!api.startsWith("http://") && !api.startsWith("https://")) {
                    Toast.makeText(getContext(), "接口地址需以 http:// 或 https:// 开头", Toast.LENGTH_SHORT).show();
                    return;
                }
                applyApi(api);
            }
        });

        findViewById(R.id.apiMgrPreset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                input.setText(DefaultConfig.PRESET_CMS_API);
                input.setSelection(input.getText().length());
                Toast.makeText(getContext(), "已填入示例接口，点「添加并使用」生效", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.apiMgrClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    public void setOnApiChangeListener(OnApiChangeListener listener) {
        this.listener = listener;
    }

    private void refresh() {
        String current = Hawk.get(HawkConfig.API_URL, "");
        tvCurrent.setText(TextUtils.isEmpty(current) ? "未配置（请手动添加接口）" : current);
        ArrayList<String> history = Hawk.get(HawkConfig.API_HISTORY, new ArrayList<String>());
        listContainer.removeAllViews();
        if (history.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText("暂无已保存接口，请在上方粘贴添加");
            empty.setTextColor(0x99FFFFFF);
            empty.setTextSize(13);
            empty.setPadding(0, 18, 0, 18);
            listContainer.addView(empty);
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (final String api : history) {
            if (TextUtils.isEmpty(api)) continue;
            View row = inflater.inflate(R.layout.item_api_manager, listContainer, false);
            TextView tvUrl = row.findViewById(R.id.tvApiMgrUrl);
            boolean active = api.equals(current);
            tvUrl.setText((active ? "● " : "") + api);
            tvUrl.setTextColor(active ? 0xFF7CFC00 : 0xFFFFFFFF);
            row.findViewById(R.id.btnApiMgrUse).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyApi(api);
                }
            });
            row.findViewById(R.id.btnApiMgrDelete).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ArrayList<String> data = Hawk.get(HawkConfig.API_HISTORY, new ArrayList<String>());
                    data.remove(api);
                    Hawk.put(HawkConfig.API_HISTORY, data);
                    refresh();
                }
            });
            listContainer.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private void applyApi(String api) {
        String oldApi = Hawk.get(HawkConfig.API_URL, "");
        HistoryHelper.setApiHistory(api);
        Hawk.put(HawkConfig.API_URL, api);
        refresh();
        if (listener != null) {
            listener.onChanged(api);
        }
        dismiss();
        if (oldApi.equals(api)) {
            Toast.makeText(getContext(), "已使用当前接口", Toast.LENGTH_SHORT).show();
        }
    }
}
