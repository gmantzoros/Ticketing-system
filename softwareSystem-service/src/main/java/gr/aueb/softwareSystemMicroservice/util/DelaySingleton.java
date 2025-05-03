package gr.aueb.softwareSystemMicroservice.util;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DelaySingleton {
    private int testDelay = 0;

    public int getTestDelay() {
        return testDelay;
    }

    public void toggleDelay() {
        this.testDelay = (testDelay == 0) ? 2000 : 0;
    }
}
