package de.shadowsoft.bowlstat.serverframework.config;

public class WebServiceConfig {

    private String bindIp;
    private int bindPort;
    private boolean logSpring;
    private boolean showBanner;

    public WebServiceConfig() {
        bindIp = "127.0.0.1";
        bindPort = 8080;
        logSpring = false;
        showBanner = false;
    }

    public boolean isShowBanner() {
        return showBanner;
    }

    public void setShowBanner(boolean showBanner) {
        this.showBanner = showBanner;
    }

    public boolean isLogSpring() {
        return logSpring;
    }

    public void setLogSpring(boolean logSpring) {
        this.logSpring = logSpring;
    }

    public String getBindIp() {
        return bindIp;
    }

    public void setBindIp(String bindIp) {
        this.bindIp = bindIp;
    }

    public int getBindPort() {
        return bindPort;
    }

    public void setBindPort(int bindPort) {
        this.bindPort = bindPort;
    }
}
