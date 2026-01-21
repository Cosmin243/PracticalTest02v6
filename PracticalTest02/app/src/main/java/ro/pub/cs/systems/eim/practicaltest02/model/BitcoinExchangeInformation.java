package ro.pub.cs.systems.eim.practicaltest02.model;

import android.support.annotation.NonNull;

import java.time.LocalTime;

public class BitcoinExchangeInformation {

    private final String value;

    private LocalTime lastUpdate;

    public BitcoinExchangeInformation(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public LocalTime getLastUpdate(){
        return lastUpdate;
    }

    public void setLastUpdate(LocalTime newUpdate){
        lastUpdate = newUpdate;
    }


}
