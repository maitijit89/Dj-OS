import wave
import math
import struct
import os

def generate_tone(filename, frequencies, duration_ms, volume=0.5, sample_rate=44100):
    num_samples = int(sample_rate * (duration_ms / 1000.0))
    
    with wave.open(filename, 'w') as wav_file:
        wav_file.setnchannels(1)
        wav_file.setsampwidth(2)
        wav_file.setframerate(sample_rate)
        
        for i in range(num_samples):
            t = float(i) / sample_rate
            
            # Envelope (Attack, Decay) for smooth sound
            envelope = 1.0
            if i < sample_rate * 0.05: # 50ms attack
                envelope = i / (sample_rate * 0.05)
            elif i > num_samples - (sample_rate * 0.1): # 100ms release
                envelope = (num_samples - i) / (sample_rate * 0.1)
                
            sample = 0
            for freq in frequencies:
                # Add harmonics for a 'premium' bell/synth sound
                sample += math.sin(2.0 * math.pi * freq * t) * 0.6
                sample += math.sin(2.0 * math.pi * freq * 2 * t) * 0.3
                sample += math.sin(2.0 * math.pi * freq * 3 * t) * 0.1
                
            sample = sample * volume * envelope
            
            # Clip to range
            sample = max(-1.0, min(1.0, sample))
            
            # Convert to 16-bit PCM
            val = int(sample * 32767.0)
            wav_file.writeframes(struct.pack('<h', val))

# Ensure directories exist
os.makedirs('vendor/jmos/prebuilt/common/media/audio/ringtones', exist_ok=True)
os.makedirs('vendor/jmos/prebuilt/common/media/audio/notifications', exist_ok=True)
os.makedirs('vendor/jmos/prebuilt/common/media/audio/alarms', exist_ok=True)

# Generate Notification Sound (Bright, short chord)
generate_tone('vendor/jmos/prebuilt/common/media/audio/notifications/JM_Notification.wav', [880.0, 1108.73, 1318.51], 500, 0.4)

# Generate Ringtone (Repeating melody pattern)
generate_tone('vendor/jmos/prebuilt/common/media/audio/ringtones/JM_Ringtone.wav', [523.25, 659.25, 783.99], 3000, 0.5)

# Generate Alarm (Urgent, oscillating)
generate_tone('vendor/jmos/prebuilt/common/media/audio/alarms/JM_Alarm.wav', [440.0, 466.16], 4000, 0.6)

print("Synthesized high-quality audio files.")
