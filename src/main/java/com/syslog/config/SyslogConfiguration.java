package com.syslog.config;

import java.util.Properties;

/**
 * Configuration class for Syslog Server settings.
 * This class holds all necessary configuration parameters for connecting
 * and forwarding logs to a syslog server.
 */
public class SyslogConfiguration {

    private String syslogHost;
    private int syslogPort;
    private String protocol; // TCP, UDP, or TLS
    private String facility; // Syslog facility (USER, LOCAL0-LOCAL7, etc.)
    private String appName;
    private String hostname;
    private boolean includeCallerData;
    private String messageFormat; // RFC3164 or RFC5424

    /**
     * Default constructor with standard syslog settings
     */
    public SyslogConfiguration() {
        this.syslogHost = "localhost";
        this.syslogPort = 514;
        this.protocol = "UDP";
        this.facility = "USER";
        this.appName = "JavaApp";
        this.hostname = getLocalHostname();
        this.includeCallerData = false;
        this.messageFormat = "RFC5424";
    }

    /**
     * Constructor with custom parameters
     */
    public SyslogConfiguration(String syslogHost, int syslogPort, String protocol) {
        this();
        this.syslogHost = syslogHost;
        this.syslogPort = syslogPort;
        this.protocol = protocol;
    }

    /**
     * Get local hostname
     */
    private String getLocalHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "localhost";
        }
    }

    // Getters and Setters

    public String getSyslogHost() {
        return syslogHost;
    }

    public void setSyslogHost(String syslogHost) {
        this.syslogHost = syslogHost;
    }

    public int getSyslogPort() {
        return syslogPort;
    }

    public void setSyslogPort(int syslogPort) {
        this.syslogPort = syslogPort;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getFacility() {
        return facility;
    }

    public void setFacility(String facility) {
        this.facility = facility;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public boolean isIncludeCallerData() {
        return includeCallerData;
    }

    public void setIncludeCallerData(boolean includeCallerData) {
        this.includeCallerData = includeCallerData;
    }

    public String getMessageFormat() {
        return messageFormat;
    }

    public void setMessageFormat(String messageFormat) {
        this.messageFormat = messageFormat;
    }

    /**
     * Convert configuration to properties for programmatic configuration
     */
    public Properties toProperties() {
        Properties props = new Properties();
        props.setProperty("syslog.host", syslogHost);
        props.setProperty("syslog.port", String.valueOf(syslogPort));
        props.setProperty("syslog.protocol", protocol);
        props.setProperty("syslog.facility", facility);
        props.setProperty("syslog.appName", appName);
        props.setProperty("syslog.hostname", hostname);
        props.setProperty("syslog.includeCallerData", String.valueOf(includeCallerData));
        props.setProperty("syslog.messageFormat", messageFormat);
        return props;
    }

    @Override
    public String toString() {
        return "SyslogConfiguration{" +
                "syslogHost='" + syslogHost + '\'' +
                ", syslogPort=" + syslogPort +
                ", protocol='" + protocol + '\'' +
                ", facility='" + facility + '\'' +
                ", appName='" + appName + '\'' +
                ", hostname='" + hostname + '\'' +
                ", includeCallerData=" + includeCallerData +
                ", messageFormat='" + messageFormat + '\'' +
                '}';
    }

    /**
     * Builder pattern for convenient configuration creation
     */
    public static class Builder {
        private SyslogConfiguration config;

        public Builder() {
            config = new SyslogConfiguration();
        }

        public Builder syslogHost(String host) {
            config.syslogHost = host;
            return this;
        }

        public Builder syslogPort(int port) {
            config.syslogPort = port;
            return this;
        }

        public Builder protocol(String protocol) {
            config.protocol = protocol;
            return this;
        }

        public Builder facility(String facility) {
            config.facility = facility;
            return this;
        }

        public Builder appName(String appName) {
            config.appName = appName;
            return this;
        }

        public Builder hostname(String hostname) {
            config.hostname = hostname;
            return this;
        }

        public Builder includeCallerData(boolean include) {
            config.includeCallerData = include;
            return this;
        }

        public Builder messageFormat(String format) {
            config.messageFormat = format;
            return this;
        }

        public SyslogConfiguration build() {
            return config;
        }
    }
}
