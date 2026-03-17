package org.wonderly.swing;

import javax.swing.*;
import javax.security.auth.*;
import java.security.*;
import java.util.logging.*;

/**
 * This is a modified version of the 3rd version of SwingWorker (also known as
 * SwingWorker 3), an abstract class that you subclass to
 * perform GUI-related work in a dedicated thread.  For
 * instructions on using this class, see:
 * 
 * http://java.sun.com/docs/books/tutorial/uiswing/misc/threads.html
 *
 * Note that the API changed slightly in the 3rd version:
 * You must now invoke start() on the SwingWorker after
 * creating it.
 *
 * Modified by <a href="mailto:gregg.wonderly@pobox.com">Gregg Wonderly</a>
 * to include added functionality to 
 * work in conjunction with the ComponentUpdateThread class.
 *
 *  @author Gregg Wonderly <a href="mailto:gregg.wonderly@pobox.com">gregg.wonderly@pobox.com</a>
 */ 
public abstract class SwingWorker<R> {
    private volatile R value;  // see getValue(), setValue()
    private final Thread thread;
	private volatile Subject subj;
	private volatile ClassLoader ctxLoader;
	private volatile AccessControlContext ctx;
	private static final Logger log = Logger.getLogger( SwingWorker.class.getName() );

	protected final void collectContext() throws PrivilegedActionException {
		ctxLoader = Thread.currentThread().getContextClassLoader();
		subj = Subject.getSubject( ctx = AccessController.getContext() );
	}

    /** 
     * Class to maintain reference to current worker thread
     * under separate synchronization control.
     */
    private static class ThreadVar {
        private Thread thread;
        ThreadVar(Thread t) { thread = t; }
        synchronized Thread get() { return thread; }
        synchronized void clear() { thread = null; }
    }

    private ThreadVar threadVar;

    /** 
     * Get the value produced by the worker thread, or null if it 
     * hasn't been constructed yet.
	 * @return 
     */
    protected synchronized R getValue() { 
        return value; 
    }

    /** 
     * Set the value produced by worker thread 
     */
    private synchronized void setValue(R x) { 
        value = x; 
    }

    /** 
     * Compute the value to be returned by the <code>get</code> method. 
	 * @return 
     */
    public abstract R construct();

    /**
     * Called on the event dispatching thread (not on the worker thread)
     * after the <code>construct</code> method has returned.
     */
    public void finished() {
    }

    /**
     * A new method that interrupts the worker thread.  Call this method
     * to force the worker to stop what it's doing.
     */
    public void interrupt() {
        Thread t = threadVar.get();
        if (t != null) {
            t.interrupt();
        }
        threadVar.clear();
    }

    /**
     * Return the value created by the <code>construct</code> method.  
     * Returns null if either the constructing thread or the current
     * thread was interrupted before a value was produced.
     * 
     * @return the value created by the <code>construct</code> method
     */
    public Object get() {
        while (true) {  
            Thread t = threadVar.get();
            if (t == null) {
                return getValue();
            }
            try {
                t.join();
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // propagate
                return null;
            }
        }
    }
    
    public boolean setupFailed() {
    	return interrupted != null || target != null;
    }
    
    public InterruptedException getInterruptedException() {
    	return interrupted;
    }
    
    public java.lang.reflect.InvocationTargetException getInvocationTargetException() {
    	return target;
    }
    
    InterruptedException interrupted;
    java.lang.reflect.InvocationTargetException target;

    /**
     *  Override this method with an implementation that sets up your
     *  environment such as setting wait cursors, disabling components etc.
     *  This is called in the context of SwingUtilities.invokeAndWait()
     */
    protected void setup() {
    }
    
    public abstract class InContextRunnable implements Runnable {
    	public abstract Object doRun();
		@Override
    	public void run() {
    		Thread th = Thread.currentThread();
    		ClassLoader ld = th.getContextClassLoader();
    		try {
    			th.setContextClassLoader( ctxLoader );
    			if( subj == null ) {
    				doRun();
    			} else {
    				Subject.doAsPrivileged(subj, (PrivilegedAction) this::doRun, ctx);
    			}
    		} finally {
    			th.setContextClassLoader( ld );
    		}
    	}
    }

    /**
     * Start a thread that will call the <code>construct</code> method
     * and then exit.
     */
    public SwingWorker() {
    	try {
    		collectContext();
    	} catch( PrivilegedActionException ex ) {
    		log.log( Level.SEVERE, ex.toString(), ex );
    	}
  
        final Runnable doFinished = new InContextRunnable() {
		   @Override
           public Object doRun() { finished(); return null; }
        };
        
        final Runnable doSetup = new InContextRunnable() {
		   @Override
           public Object doRun() { setup(); return null; }
        };

        Runnable doConstruct = () -> {
			try {
				SwingUtilities.invokeAndWait( doSetup );
				setValue( construct() );
			} catch( InterruptedException ex ) {
				interrupted = ex;
			} catch( java.lang.reflect.InvocationTargetException ex ) {
				target = ex;
			} finally {
				threadVar.clear();
			}
			
			SwingUtilities.invokeLater(doFinished);
		};

        thread = new Thread(doConstruct);
        threadVar = new ThreadVar(thread);
    }

    /**
     * Start the worker thread.
     */
    public void start() {
        Thread t = threadVar.get();
        if (t != null) {
            t.start();
        }
    }
}