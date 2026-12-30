package com.kuro.app;

import android.app.Activity;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import com.kuro.R;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.CRC32;

public class MainActivity extends Activity {
    private TextView signature1, signature2;
    private TextView apkPath1, apkPath2, apkPath3, apkPath4;
    private TextView apkcrc;
    private TextView apkinstaller1, apkinstaller2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        loadPackageDetails();
    }

    private void bindViews() {
        signature1 = findViewById(R.id.signature1);
        signature2 = findViewById(R.id.signature2);
        apkPath1 = findViewById(R.id.apkPath1);
        apkPath2 = findViewById(R.id.apkPath2);
        apkPath3 = findViewById(R.id.apkPath3);
        apkPath4 = findViewById(R.id.apkPath4);
        apkcrc = findViewById(R.id.apkcrc);
        apkinstaller1 = findViewById(R.id.apkinstaller1);
        apkinstaller2 = findViewById(R.id.apkinstaller2);
    }

    @SuppressWarnings("deprecation")
    private void loadPackageDetails() {
        PackageManager pm = getPackageManager();
        String packageName = getPackageName();

        try {
            PackageInfo info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
            String digest = info.signatures != null && info.signatures.length > 0
                    ? sha256(info.signatures[0].toByteArray()) : "Not available";
            signature1.setText("SHA-256 (legacy API)\\n" + digest);
        } catch (Exception e) {
            signature1.setText("SHA-256 (legacy API)\\nUnavailable: " + safeMessage(e));
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                PackageInfo info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
                String digest = info.signingInfo != null
                        && info.signingInfo.getApkContentsSigners() != null
                        && info.signingInfo.getApkContentsSigners().length > 0
                        ? sha256(info.signingInfo.getApkContentsSigners()[0].toByteArray())
                        : "Not available";
                signature2.setText("SHA-256 (current API)\\n" + digest);
            } catch (Exception e) {
                signature2.setText("SHA-256 (current API)\\nUnavailable: " + safeMessage(e));
            }
        } else {
            signature2.setText("SHA-256 (current API)\\nRequires Android 9 or newer");
        }

        try {
            PackageInfo info = pm.getPackageInfo(packageName, 0);
            String source = info.applicationInfo.sourceDir;
            String publicSource = info.applicationInfo.publicSourceDir;
            apkPath1.setText("PackageManager sourceDir\\n" + value(source)
                    + "\\npublicSourceDir: " + value(publicSource));
            apkPath2.setText("ApplicationInfo sourceDir\\n" + value(getApplicationInfo().sourceDir)
                    + "\\npublicSourceDir: " + value(getApplicationInfo().publicSourceDir));
            apkPath3.setText("getPackageCodePath()\\n" + value(getPackageCodePath()));
            apkPath4.setText("getPackageResourcePath()\\n" + value(getPackageResourcePath()));
        } catch (Exception e) {
            String error = "Unavailable: " + safeMessage(e);
            apkPath1.setText("Package source path\\n" + error);
            apkPath2.setText("Application source path\\n" + error);
            apkPath3.setText("Package code path\\n" + error);
            apkPath4.setText("Package resource path\\n" + error);
        }

        try {
            String installer = pm.getInstallerPackageName(packageName);
            apkinstaller1.setText("Installer package\\n" + value(installer));
        } catch (Exception e) {
            apkinstaller1.setText("Installer package\\nUnavailable: " + safeMessage(e));
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                InstallSourceInfo source = pm.getInstallSourceInfo(packageName);
                String initiating = value(source.getInitiatingPackageName());
                String originating = value(source.getOriginatingPackageName());
                String installing = value(source.getInstallingPackageName());
                String signer = source.getInitiatingPackageSigningInfo() != null
                        && source.getInitiatingPackageSigningInfo().getApkContentsSigners().length > 0
                        ? sha256(source.getInitiatingPackageSigningInfo()
                                .getApkContentsSigners()[0].toByteArray()) : "Not available";
                apkinstaller2.setText("Initiating package: " + initiating
                        + "\\nInitiator SHA-256: " + signer
                        + "\\nOriginating package: " + originating
                        + "\\nInstalling package: " + installing);
            } catch (Exception e) {
                apkinstaller2.setText("Install source details\\nUnavailable: " + safeMessage(e));
            }
        } else {
            apkinstaller2.setText("Install source details\\nRequires Android 11 or newer");
        }

        try {
            apkcrc.setText("APK CRC-32: 0x" + crc32(getPackageCodePath()));
        } catch (IOException e) {
            apkcrc.setText("APK CRC-32: unavailable (" + safeMessage(e) + ")");
        }
    }

    private static String sha256(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder result = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                result.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return result.toString();
        } catch (Exception e) {
            return "Unavailable: " + safeMessage(e);
        }
    }

    private static String crc32(String path) throws IOException {
        CRC32 crc = new CRC32();
        byte[] buffer = new byte[8192];
        try (FileInputStream input = new FileInputStream(path)) {
            int count;
            while ((count = input.read(buffer)) != -1) {
                crc.update(buffer, 0, count);
            }
        }
        return String.format(Locale.US, "%08x", crc.getValue());
    }

    private static String value(String value) {
        return value == null || value.trim().isEmpty() ? "Not available" : value;
    }

    private static String safeMessage(Exception error) {
        String message = error.getMessage();
        return message == null || message.trim().isEmpty()
                ? error.getClass().getSimpleName() : message;
    }
}
