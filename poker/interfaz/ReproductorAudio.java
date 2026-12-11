package interfaz;

import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;

// reproduce archivos wav opcionales
public class ReproductorAudio {

    private static final String CARPETA = "poker/audio/";

    private Clip ambiente;
    private boolean silencio;

    public ReproductorAudio() {
    }

    public void iniciarAmbiente() {
        if (silencio || ambiente != null) {
            return;
        }

        ambiente = cargar("ambiente.wav");
        if (ambiente != null) {
            ambiente.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void detenerAmbiente() {
        if (ambiente != null) {
            ambiente.stop();
            ambiente.close();
            ambiente = null;
        }
    }

    public void efecto(String archivo) {
        if (silencio) {
            return;
        }

        final Clip clip = cargar(archivo);
        if (clip == null) {
            return;
        }

        clip.addLineListener(new LineListener() {
            public void update(LineEvent evento) {
                if (evento.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            }
        });
        clip.start();
    }

    public void alternarSilencio() {
        silencio = !silencio;
        if (silencio) {
            detenerAmbiente();
        } else {
            iniciarAmbiente();
        }
    }

    public boolean isSilencio() {
        return silencio;
    }

    private Clip cargar(String nombre) {
        File archivo = new File(CARPETA + nombre);
        if (!archivo.exists()) {
            return null;
        }

        try {
            AudioInputStream flujo = AudioSystem.getAudioInputStream(archivo);
            Clip clip = AudioSystem.getClip();
            clip.open(flujo);
            flujo.close();
            return clip;
        } catch (Exception e) {
            return null;
        }
    }
}
