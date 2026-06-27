package com.file.app.event;

import com.file.app.ui.activity.paid.item.PayTypeItem;

public interface PayWayEvent {
    public void onEvent(PayTypeItem payway);
}
