/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.function.Gaussian;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.ArrayRealVector;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.distance.DistanceMeasure;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.MapUtils;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.Network;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.Neuron;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.UpdateAction;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm.LearningFactorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm.NeighbourhoodSizeFunction;
import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicLong;

public class KohonenUpdateAction
implements UpdateAction {
    private final DistanceMeasure distance;
    private final LearningFactorFunction learningFactor;
    private final NeighbourhoodSizeFunction neighbourhoodSize;
    private final AtomicLong numberOfCalls = new AtomicLong(0L);

    public KohonenUpdateAction(DistanceMeasure distance, LearningFactorFunction learningFactor, NeighbourhoodSizeFunction neighbourhoodSize) {
        this.distance = distance;
        this.learningFactor = learningFactor;
        this.neighbourhoodSize = neighbourhoodSize;
    }

    public void update(Network net, double[] features) {
        long numCalls = this.numberOfCalls.incrementAndGet() - 1L;
        double currentLearning = this.learningFactor.value(numCalls);
        Neuron best = this.findAndUpdateBestNeuron(net, features, currentLearning);
        int currentNeighbourhood = this.neighbourhoodSize.value(numCalls);
        Gaussian neighbourhoodDecay = new Gaussian(currentLearning, 0.0, currentNeighbourhood);
        if (currentNeighbourhood > 0) {
            Collection<Neuron> neighbours = new HashSet<Neuron>();
            neighbours.add(best);
            HashSet<Neuron> exclude = new HashSet<Neuron>();
            exclude.add(best);
            int radius = 1;
            do {
                neighbours = net.getNeighbours(neighbours, exclude);
                for (Neuron n : neighbours) {
                    this.updateNeighbouringNeuron(n, features, neighbourhoodDecay.value(radius));
                }
                exclude.addAll(neighbours);
            } while (++radius <= currentNeighbourhood);
        }
    }

    public long getNumberOfCalls() {
        return this.numberOfCalls.get();
    }

    private boolean attemptNeuronUpdate(Neuron n, double[] features, double learningRate) {
        double[] expect = n.getFeatures();
        double[] update = this.computeFeatures(expect, features, learningRate);
        return n.compareAndSetFeatures(expect, update);
    }

    private void updateNeighbouringNeuron(Neuron n, double[] features, double learningRate) {
        while (!this.attemptNeuronUpdate(n, features, learningRate)) {
        }
    }

    private Neuron findAndUpdateBestNeuron(Network net, double[] features, double learningRate) {
        Neuron best;
        while (!this.attemptNeuronUpdate(best = MapUtils.findBest(features, net, this.distance), features, learningRate)) {
        }
        return best;
    }

    private double[] computeFeatures(double[] current, double[] sample, double learningRate) {
        ArrayRealVector c = new ArrayRealVector(current, false);
        ArrayRealVector s = new ArrayRealVector(sample, false);
        return s.subtract(c).mapMultiplyToSelf(learningRate).add(c).toArray();
    }
}

