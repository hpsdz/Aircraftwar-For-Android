package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;

import java.util.List;

public interface bulletStrategy {
    List<BaseBullet> changeShoot(AbstractAircraft aircraft);
}
