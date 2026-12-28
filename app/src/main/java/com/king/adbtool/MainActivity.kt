package com.king.adbtool

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var tvOutput: TextView
    private lateinit var etCustomCmd: EditText
    private lateinit var etFilePath: EditText
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvOutput = findViewById(R.id.tvOutput)
        etCustomCmd = findViewById(R.id.etCustomCmd)
        etFilePath = findViewById(R.id.etFilePath)
        scrollView = findViewById(R.id.scrollView)

        // --- ADB CONTROLS ---
        findViewById<Button>(R.id.btnAdbDevices).setOnClickListener { runCmd("adb devices -l") }
        findViewById<Button>(R.id.btnAdbInfo).setOnClickListener {
            runCmd("adb shell getprop ro.product.model; adb shell getprop ro.build.version.release; adb shell getprop ro.product.cpu.abi; adb shell getprop ro.boot.verifiedbootstate")
        }
        findViewById<Button>(R.id.btnRebootSystem).setOnClickListener { runCmd("adb reboot") }
        findViewById<Button>(R.id.btnRebootRecovery).setOnClickListener { runCmd("adb reboot recovery") }
        findViewById<Button>(R.id.btnRebootBootloader).setOnClickListener { runCmd("adb reboot bootloader") }
        findViewById<Button>(R.id.btnRebootFastbootd).setOnClickListener { runCmd("adb reboot fastboot") }
        findViewById<Button>(R.id.btnRebootEdl).setOnClickListener { runCmd("adb reboot edl") }
        findViewById<Button>(R.id.btnAdbLogcat).setOnClickListener { runCmd("adb logcat -d -t 50") }

        // --- ADB SIDELOAD & APK ---
        findViewById<Button>(R.id.btnSideload).setOnClickListener {
            val path = etFilePath.text.toString().trim()
            if (path.isNotEmpty()) runCmd("adb sideload \"$path\"")
            else log("ERR: Pehle file path box mein .zip file ka path daalo.")
        }
        findViewById<Button>(R.id.btnInstallApk).setOnClickListener {
            val path = etFilePath.text.toString().trim()
            if (path.isNotEmpty()) runCmd("adb install -r \"$path\"")
            else log("ERR: Pehle file path box mein .apk file ka path daalo.")
        }

        // --- FASTBOOT CONTROLS ---
        findViewById<Button>(R.id.btnFbDevices).setOnClickListener { runCmd("fastboot devices") }
        findViewById<Button>(R.id.btnFbGetVar).setOnClickListener { runCmd("fastboot getvar all") }
        findViewById<Button>(R.id.btnSlotCheck).setOnClickListener { runCmd("fastboot getvar current-slot") }
        findViewById<Button>(R.id.btnSlotA).setOnClickListener { runCmd("fastboot --set-active=a") }
        findViewById<Button>(R.id.btnSlotB).setOnClickListener { runCmd("fastboot --set-active=b") }
        findViewById<Button>(R.id.btnFbReboot).setOnClickListener { runCmd("fastboot reboot") }
        findViewById<Button>(R.id.btnFbRebootBL).setOnClickListener { runCmd("fastboot reboot bootloader") }
        findViewById<Button>(R.id.btnFbRebootFastbootd).setOnClickListener { runCmd("fastboot reboot fastboot") }

        // --- FASTBOOT FLASHING ---
        findViewById<Button>(R.id.btnFlashBoot).setOnClickListener { flashPartition("boot") }
        findViewById<Button>(R.id.btnFlashInitBoot).setOnClickListener { flashPartition("init_boot") }
        findViewById<Button>(R.id.btnFlashRecovery).setOnClickListener { flashPartition("recovery") }
        findViewById<Button>(R.id.btnFlashVbmeta).setOnClickListener {
            val path = etFilePath.text.toString().trim()
            if (path.isNotEmpty()) runCmd("fastboot --disable-verity --disable-verification flash vbmeta \"$path\"")
            else log("ERR: Pehle vbmeta.img ka path daalo.")
        }
        findViewById<Button>(R.id.btnFbWipe).setOnClickListener { runCmd("fastboot -w") }

        // --- BOOTLOADER ---
        findViewById<Button>(R.id.btnBlUnlock).setOnClickListener { runCmd("fastboot flashing unlock") }
        findViewById<Button>(R.id.btnOemUnlock).setOnClickListener { runCmd("fastboot oem unlock") }

        // --- CUSTOM COMMAND TERMINAL ---
        findViewById<Button>(R.id.btnRunCustom).setOnClickListener {
            val cmd = etCustomCmd.text.toString().trim()
            if (cmd.isNotEmpty()) runCmd(cmd)
        }
        findViewById<Button>(R.id.btnClearLog).setOnClickListener {
            tvOutput.text = "Terminal cleared.\n"
        }
    }

    private fun flashPartition(partition: String) {
        val path = etFilePath.text.toString().trim()
        if (path.isNotEmpty()) {
            runCmd("fastboot flash $partition \"$path\"")
        } else {
            log("ERR: Pehle file path box mein $partition.img ka path daalo.")
        }
    }

    private fun runCmd(cmd: String) {
        log("\n$ $cmd")
        lifecycleScope.launch {
            val result = CommandRunner.execute(cmd)
            log(result)
        }
    }

    private fun log(text: String) {
        tvOutput.append("$text\n")
        scrollView.post { scrollView.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}
