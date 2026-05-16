package com.example.tool.tools.network;
import java.util.ArrayList;
import java.util.ArrayList;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class NetworkAnalyzer {
    
    private Context context;
    private ConnectivityManager connectivityManager;
    private WifiManager wifiManager;
    
    public NetworkAnalyzer(Context context) {
        this.context = context;
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    }
    
    public NetworkInfo getNetworkInfo() {
        NetworkInfo info = new NetworkInfo();
        
        Network currentNetwork = connectivityManager.getActiveNetwork();
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(currentNetwork);
        LinkProperties linkProperties = connectivityManager.getLinkProperties(currentNetwork);
        
        if (capabilities != null) {
            // Determine network type
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                info.type = "WiFi";
                getWifiInfo(info);
            } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                info.type = "Mobile Data";
            } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                info.type = "Ethernet";
            } else {
                info.type = "Unknown";
            }
            
            // Get bandwidth info
            info.downstreamBandwidth = capabilities.getLinkDownstreamBandwidthKbps();
            info.upstreamBandwidth = capabilities.getLinkUpstreamBandwidthKbps();
            
            // Check capabilities
            info.vpnActive = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
            info.wifiAware = capabilities.hasCapability(25);
        }
        
        if (linkProperties != null) {
            // Get IP addresses
            info.ipAddresses = new ArrayList<>();
            info.dnsServers = new ArrayList<>();
            
            for (LinkAddress address : linkProperties.getLinkAddresses()) {
                info.ipAddresses.add(address.getAddress().getHostAddress());
            }
            
            for (InetAddress dns : linkProperties.getDnsServers()) {
                info.dnsServers.add(dns.getHostAddress());
            }
            
            info.gateway = linkProperties.getRoutes().stream()
                .filter(route -> route.hasGateway())
                .findFirst()
                .map(route -> route.getGateway().getHostAddress())
                .orElse("Unknown");
            
            info.interfaceName = linkProperties.getInterfaceName();
        }
        
        info.macAddress = getMacAddress();
        
        return info;
    }
    
    private void getWifiInfo(NetworkInfo info) {
        if (wifiManager != null) {
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            if (wifiInfo != null) {
                info.ssid = wifiInfo.getSSID().replace("\"", "");
                info.bssid = wifiInfo.getBSSID();
                info.rssi = wifiInfo.getRssi();
                info.linkSpeed = wifiInfo.getLinkSpeed();
                info.frequency = wifiInfo.getFrequency();
                
                // Convert RSSI to percentage
                info.signalStrength = (int) ((wifiInfo.getRssi() + 100) * 100 / 70);
                if (info.signalStrength > 100) info.signalStrength = 100;
                if (info.signalStrength < 0) info.signalStrength = 0;
            }
        }
    }
    
    private String getMacAddress() {
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface networkInterface : interfaces) {
                if (!networkInterface.getName().equals("wlan0")) continue;
                
                byte[] macBytes = networkInterface.getHardwareAddress();
                if (macBytes == null) return "Unknown";
                
                StringBuilder mac = new StringBuilder();
                for (byte b : macBytes) {
                    mac.append(String.format("%02X:", b));
                }
                if (mac.length() > 0) {
                    mac.deleteCharAt(mac.length() - 1);
                }
                return mac.toString();
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }
    
    public String getPublicIpAddress() {
        // Implement public IP lookup
        return "Not implemented";
    }
    
    public boolean isInternetAvailable() {
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) return false;
        
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null && 
               capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
    
    public double calculateNetworkQuality() {
        NetworkInfo info = getNetworkInfo();
        
        if ("WiFi".equals(info.type)) {
            // WiFi quality based on signal strength
            if (info.signalStrength >= 80) return 4.0;
            if (info.signalStrength >= 60) return 3.5;
            if (info.signalStrength >= 40) return 3.0;
            if (info.signalStrength >= 20) return 2.0;
            return 1.0;
        } else if ("Mobile Data".equals(info.type)) {
            // Mobile data quality based on technology
            // This would require TelephonyManager
            return 2.5;
        }
        
        return 1.0;
    }
    
    public static class NetworkInfo {
        public String type;
        public String ssid;
        public String bssid;
        public String macAddress;
        public int rssi;
        public int signalStrength;
        public int linkSpeed;
        public int frequency;
        public int downstreamBandwidth;
        public int upstreamBandwidth;
        public boolean vpnActive;
        public boolean wifiAware;
        public List<String> ipAddresses;
        public List<String> dnsServers;
        public String gateway;
        public String interfaceName;
        
        public NetworkInfo() {
            this.type = "Unknown";
            this.ssid = "Unknown";
            this.bssid = "Unknown";
            this.macAddress = "Unknown";
            this.gateway = "Unknown";
            this.interfaceName = "Unknown";
        }
    }
}











