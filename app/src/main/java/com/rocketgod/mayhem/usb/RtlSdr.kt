package com.rocketgod.mayhem.usb

import android.hardware.usb.UsbDevice
import com.rocketgod.mayhem.Diag
import com.rocketgod.mayhem.core.SdrEngine

/** The app's own RTL-SDR: one [RtlSdrDongle] feeding [SdrEngine]. */
object RtlSdr : RtlSdrDongle(EngineSink) {
    const val MIN_HZ = RtlSdrDongle.MIN_HZ
    const val MAX_HZ = RtlSdrDongle.MAX_HZ
    const val MAX_GAIN_DB = RtlSdrDongle.MAX_GAIN_DB
    const val GAIN_AUTO = RtlSdrDongle.GAIN_AUTO
    val IDS get() = RtlSdrDongle.IDS
    fun isRtlSdr(d: UsbDevice) = RtlSdrDongle.isRtlSdr(d)
}

private object EngineSink : RtlSdrDongle.Sink {
    override fun opening() = SdrEngine.syncDriver()
    override fun streaming(label: String, rateHz: Int) {
        SdrEngine.sourceLabel = label
        SdrEngine.onSource(rateHz)
        SdrEngine.driftAudio = false   // a USB radio is on the phone's clock: its audio goes out untouched
        SdrEngine.setActive(true)
    }
    override fun rateChanged(rateHz: Int) = SdrEngine.onSource(rateHz)
    override fun poolStarted(rateHz: Int, poolSamples: Int, bufferSamples: Int) = SdrEngine.streamStart(rateHz, poolSamples, bufferSamples)
    override fun onIq(buf: ByteArray, len: Int) = SdrEngine.onIq(buf, len)
    override fun stopped() = SdrEngine.setActive(false)
    override fun log(line: String) = Diag.log(line)
}
