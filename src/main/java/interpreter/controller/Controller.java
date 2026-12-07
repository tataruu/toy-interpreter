package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

import static interpreter.controller.GarbageCollector.getAddrFromSymTable;
import static interpreter.controller.GarbageCollector.unsafeGarbageCollector;

public class Controller {
    private IRepository repo;
    private boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag){
        this.repo = repo;
        this.displayFlag = displayFlag;
    }


    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();
        repo.logPrgStateExec(prg);
        display(prg);
        while(!prg.getExeStack().isEmpty()){
            prg.oneStep();
            repo.logPrgStateExec(prg);                      // before the garbage collection
            prg.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()));
            repo.logPrgStateExec(prg);                      // after the garbage collection
            display(prg);
        }
        }


    private void display(PrgState prg){
        if(displayFlag){
            System.out.println(prg.toString());
        }
    }

    public void setDisplayFlag(boolean displayFlag){
        this.displayFlag = displayFlag;
    }

}
