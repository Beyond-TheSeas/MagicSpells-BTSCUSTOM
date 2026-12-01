/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.genetics;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.Chromosome;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.ChromosomePair;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.GeneticAlgorithm;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.ListPopulation;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.Population;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.SelectionPolicy;
import java.util.ArrayList;

public class TournamentSelection
implements SelectionPolicy {
    private int arity;

    public TournamentSelection(int arity) {
        this.arity = arity;
    }

    public ChromosomePair select(Population population) throws MathIllegalArgumentException {
        return new ChromosomePair(this.tournament((ListPopulation)population), this.tournament((ListPopulation)population));
    }

    private Chromosome tournament(ListPopulation population) throws MathIllegalArgumentException {
        if (population.getPopulationSize() < this.arity) {
            throw new MathIllegalArgumentException(LocalizedFormats.TOO_LARGE_TOURNAMENT_ARITY, this.arity, population.getPopulationSize());
        }
        ListPopulation tournamentPopulation = new ListPopulation(this.arity){

            public Population nextGeneration() {
                return null;
            }
        };
        ArrayList<Chromosome> chromosomes = new ArrayList<Chromosome>(population.getChromosomes());
        for (int i = 0; i < this.arity; ++i) {
            int rind = GeneticAlgorithm.getRandomGenerator().nextInt(chromosomes.size());
            tournamentPopulation.addChromosome((Chromosome)chromosomes.get(rind));
            chromosomes.remove(rind);
        }
        return tournamentPopulation.getFittestChromosome();
    }

    public int getArity() {
        return this.arity;
    }

    public void setArity(int arity) {
        this.arity = arity;
    }
}

