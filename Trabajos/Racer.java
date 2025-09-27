import kareltherobot.*;
import java.awt.Color;
import java.lang.ModuleLayer.Controller;

// boolean anyBeepersInBeeperBag()
// Determina si el robot tiene algún beeper en su bolsa de beepers.
// boolean facingEast()
// Determine si el robot está mirando hacia el Este o no.
// boolean facingNorth()
// Determine si el robot está mirando hacia el Norte o no.
// boolean facingSouth()
// Determine si el robot está mirando hacia el Sur o no.
// boolean facingWest()
// Determine si el robot está mirando hacia el Oeste o no.
// boolean frontIsClear()
// Determina si el frente del robot está libre o si está mirando un muro.
// boolean nextToABeeper()
// Determina si el robot está en la misma esquina de un beeper.
// void move()
// Mueve el robot al siguiente cruce dependiendo de donde esté mirando.
// void pickBeeper()
// Recoge un beeper de la esquina donde se encuentra el robot y lo lleva a la bolsa de beepers.
// void putBeeper()
// Coloca un beeper que se encuentra en la bolsa de beepers y lo coloca en la
// esquina donde se encuentra el robot.
// void turnLeft()
// Gira el robot 90 grados a la izquierda.
// void turnOff()
// Apaga el robot y lo coloca en color gris.

// Avenue (eje x)
// Street (eje y)

public class Racer extends Robot implements Runnable {
    private int street;
    private int avenue;
    private final TrafficController controller;

    public Racer(int Street, int Avenue, Direction direction, int beeps, Color color, TrafficController controller) {
        super(Street, Avenue, direction, beeps, color);
        this.street = Street;
        this.avenue = Avenue;
        this.controller = controller;
        World.setupThread(this);
    }

    public int getAvenue() {
        return this.avenue;
    }

    public int getStreet() {
        return this.street;
    }

    @Override
    public void move() {
        int nextStreet = street;
        int nextAvenue = avenue;

        if(facingEast()) nextAvenue++;
        else if(facingWest()) nextAvenue--;
        else if(facingNorth()) nextStreet++;
        else if(facingSouth()) nextStreet--;

        PositionLock.acquire(nextStreet, nextAvenue);
        PositionLock.release(street, avenue);

        super.move();

        this.street = nextStreet;
        this.avenue = nextAvenue;
    }

    enum RacerState {
        PICK_BEEPER,
        PUT_BEEPER,
        BLUE_PARKING,
        GREEN_PARKING,
        SHORT_OR_LONG_BLUE,
        SHORT_OR_LONG_GREEN,
        BLUE1,
        BLUE2,
        BLUE3,
        GREEN1,
        GREEN2,
        GREEN3,
        GREEN4,
        BLUE_OR_GREEN,
        LONG_BLUE,
        LONG_GREEN,
        WAIT_STATION
    }

    @Override
    public void run() {
        PositionLock.acquire(this.street, this.avenue);
        RacerState state = RacerState.PICK_BEEPER;
        
        while(true) {
            switch (state) {
                case PICK_BEEPER:
                    if(nextToABeeper()) for (int i = 0; i < 4; i++) pickBeeper();
                    state = RacerState.BLUE_OR_GREEN;
                    break;
                
                case BLUE_OR_GREEN:
                    if(getAvenue()==7) state = RacerState.SHORT_OR_LONG_BLUE;
                    if(getAvenue()==23) state = RacerState.SHORT_OR_LONG_GREEN;
                    break;
                    
                case SHORT_OR_LONG_BLUE:
                    for(int i=0; i<4; i++) move();
                    if(controller.tryAcquire("blue1")) {
                        while(frontIsClear() && getAvenue()<15) move();
                        state = RacerState.BLUE1;
                    }
                    else {
                        state = RacerState.LONG_BLUE;
                    }
                    break;
                
                case SHORT_OR_LONG_GREEN:
                    move();
                    if(controller.tryAcquire("green1")) {
                        move();
                        turnLeft();
                        while(frontIsClear() && getAvenue()<29) move();
                        state = RacerState.GREEN1;
                    } else {
                        state = RacerState.LONG_GREEN;
                    } 
                    
                    break;
                
                case GREEN1:
                    if(controller.availablePermits("green2") > 0) {
                        try {
                            controller.acquire("stretch3");
                            controller.release("green1");
                            while(frontIsClear()) move();
                            for(int i=0; i<3; i++) turnLeft();
                            for(int i=0; i<5; i++) move();
                            for(int i=0; i<3; i++) turnLeft();
                            controller.acquire("green2");
                            controller.release("stretch3");
                            move();
                            turnLeft();
                            while(frontIsClear() && getStreet()>2) move();
                            state = RacerState.GREEN2;
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    } else {
                        try { Thread.sleep(50); } catch (InterruptedException e) { e.printStackTrace(); }
                    }
                    break;

                case GREEN2:
                    if(controller.availablePermits("green3") > 0) {
                        try {
                            controller.acquire("stretch2");
                            controller.release("green2");
                            while(frontIsClear()) move();
                            for(int i=0; i<3; i++) turnLeft();
                            for(int i=0; i<3; i++) move();
                            for(int i=0; i<3; i++) turnLeft();
                            controller.acquire("green3");
                            controller.release("stretch2");
                            move();
                            turnLeft();
                            while(frontIsClear() && getAvenue()>22) move();
                            state = RacerState.GREEN3;
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        
                    } else {
                        try { Thread.sleep(50); } catch (InterruptedException e) { }
                    }
                    break;

                case GREEN3:
                    if(controller.availablePermits("green4") > 0) {
                        try {
                            controller.acquire("stretch1");
                            controller.release("green3");
                            while(frontIsClear()) move();
                            turnLeft();
                            move();
                            for(int i=0; i<3; i++) turnLeft();
                            for(int i=0; i<5; i++) move();
                            for(int i=0; i<3; i++) turnLeft();
                            controller.acquire("green4");
                            controller.release("stretch1");
                            move();
                            turnLeft();
                            while(frontIsClear() && getAvenue()>12) move();
                            controller.release("green4");
                            while(frontIsClear() && getAvenue()>9) move();
                            state = RacerState.PUT_BEEPER;
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }   
                    } else {
                        try { Thread.sleep(50); } catch (InterruptedException e) { }
                    }
                    break;

                case LONG_GREEN:
                    for(int i=0; i<3; i++) turnLeft();
                    while(true) {
                        while(frontIsClear()) move();
                        if(getStreet()==2 && getAvenue()==10) break;
                        turnLeft();
                        if(!frontIsClear()) {
                            turnLeft();
                            turnLeft();
                        }
                    }
                    for(int i=0; i<3; i++) turnLeft();
                    move();
                    state = RacerState.PUT_BEEPER;
                    break;

                case LONG_BLUE:
                    while(true) {
                        turnLeft();
                        if(!frontIsClear()) {
                            turnLeft();
                            turnLeft();
                        }
                        if(getStreet()==10 && getAvenue()==20) break;
                        while(frontIsClear()) move();
                    }
                    try {
                        controller.acquire("green1");
                        while(frontIsClear() && getAvenue()<29) move();
                        controller.acquire("stretch3");
                        controller.release("green1");
                        while(frontIsClear()) move();
                        controller.release("stretch3");
                        turnLeft();
                        for(int i=0; i<2; i++) move();
                        state = RacerState.PUT_BEEPER;
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    break;

                case BLUE1:
                    if(controller.availablePermits("blue2") > 0) {
                        try {
                            controller.acquire("stretch1");
                            controller.release("blue1");
                            while(frontIsClear() && getAvenue()<21) move();
                            controller.acquire("blue2");
                            controller.release("stretch1");
                            while(frontIsClear() && getAvenue()<25) move();
                            state = RacerState.BLUE2;
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    } else {
                        try { Thread.sleep(50); } catch (InterruptedException e) { }
                    }
                    break;
                
                case BLUE2:
                    if(controller.availablePermits("blue3") > 0) {
                        try {
                            controller.acquire("stretch2");
                            controller.release("blue2");
                            while(frontIsClear() && getAvenue()<29) move();
                            controller.acquire("blue3");
                            controller.release("stretch2");
                            move();
                            turnLeft();
                            while(frontIsClear() && getStreet()<4) move();
                            state = RacerState.BLUE3;
                        } catch(InterruptedException e) {
                            e.printStackTrace();
                        }
                    } else {
                        try { Thread.sleep(50); } catch (InterruptedException e) { }
                    }
                    break;
                case BLUE3:
                    try {
                        controller.acquire("stretch3");
                        controller.release("blue3");
                        
                        while(frontIsClear() && getStreet()<10) move();
                        controller.release("stretch3");
                        while(frontIsClear() && getStreet()<12) move();
                        state = RacerState.PUT_BEEPER;
                    } catch(InterruptedException e) {
                        e.printStackTrace();
                    }
                    break;

                case PUT_BEEPER:
                    if(anyBeepersInBeeperBag()) for(int i=0; i<4; i++) putBeeper();
                    if(getAvenue()==30) state = RacerState.GREEN_PARKING;
                    if(getAvenue()==9) state = RacerState.BLUE_PARKING;
                    break;
                
                case GREEN_PARKING:
                    while(true) {
                        if(getStreet()==13 && getAvenue()==23) break;
                        while(frontIsClear()) move();
                        turnLeft();
                        if(!frontIsClear()) {
                            turnLeft();
                            turnLeft();
                        }
                    }
                    state = RacerState.WAIT_STATION;
                    break;
                
                case BLUE_PARKING:
                    move();
                    for(int i=0; i<3; i++) turnLeft();
                    while(true) {
                        if(getStreet()==1 && getAvenue()==1) break;
                        while(frontIsClear()) move();
                        turnLeft();
                        if(!frontIsClear()) {
                            turnLeft();
                            turnLeft();
                        }
                    }
                    state = RacerState.WAIT_STATION;
                    break;

                case WAIT_STATION:
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    if(getStreet()==1 && getAvenue()==1) {
                        for(int i=0; i<6; i++) move();
                        state = RacerState.PICK_BEEPER;
                    }
                    if(getStreet()==13 && getAvenue()==23) {
                        move();
                        state = RacerState.PICK_BEEPER;
                    }
                    
                    break;

                default:
                    break;
                }
        }
    }
}