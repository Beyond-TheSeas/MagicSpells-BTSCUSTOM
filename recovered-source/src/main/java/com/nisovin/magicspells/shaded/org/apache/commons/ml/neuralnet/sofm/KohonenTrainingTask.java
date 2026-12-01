/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm;

import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.Network;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm.KohonenUpdateAction;
import java.util.Iterator;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class KohonenTrainingTask
implements Runnable {
    private final Network net;
    private final Iterator<double[]> featuresIterator;
    private final KohonenUpdateAction updateAction;

    public KohonenTrainingTask(Network net, Iterator<double[]> featuresIterator, KohonenUpdateAction updateAction) {
        this.net = net;
        this.featuresIterator = featuresIterator;
        this.updateAction = updateAction;
    }

    @Override
    public void run() {
        while (this.featuresIterator.hasNext()) {
            this.updateAction.update(this.net, this.featuresIterator.next());
        }
    }
}

