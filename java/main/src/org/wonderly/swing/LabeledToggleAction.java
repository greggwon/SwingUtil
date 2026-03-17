package org.wonderly.swing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.logging.*;

/**
 *  A labeled action that can toggle its selected state.  This
 *  action should be set on a JCheckBoxMenuItem or JCheckBox so
 *  that the state of that objects selected status is mirrored
 *  into this object, and then back out to any other parallel
 *  components.  The <code>setupToggleFor( ... )</code> methods
 *  will cause a new action listener to be set on this object
 *  to relay its state changes into the passed components state.
 *
 *  @author Gregg Wonderly <a href="mailto:gregg.wonderly@pobox.com">gregg.wonderly@pobox.com</a>
 */
public abstract class LabeledToggleAction extends LabeledAction {
	volatile boolean sel;
	volatile SelectChecker chk;
	final java.util.List<ActionListener> lis;
	final Logger log = Logger.getLogger( getClass().getPackage().toString() );
	
	@Override
	public String toString() {
		return getValue(Action.SHORT_DESCRIPTION)+": "+sel;
	}

	public void addActionListener( ActionListener l ) {
		lis.add(l);
	}

	public void removeActionListener( ActionListener l ) {
		lis.remove(l);
	}

	private void notifyListeners( ActionEvent ev ) {
		for( int i = 0; i < lis.size(); ++i ) {
			ActionListener al = (ActionListener)lis.get(i);
			al.actionPerformed(ev);
		}
	}
	protected void notifyListeners() {
		notifyListeners( new ActionEvent(this,1,""+isSelected()) );
	}
	public void setSelected( boolean how ) {
		sel = how;
		if( chk != null )
			chk.setSelected(how);
		notifyListeners();
	}
	public boolean isSelected() {
		if( sel && chk != null )
			return sel = chk.isSelected();
		return sel;
	}
	public LabeledToggleAction( String desc ) {
		super(desc);
		lis = new ArrayList<>();
	}
	public LabeledToggleAction( Icon icon, String desc ) {
		super(icon,desc);
		lis = new ArrayList<>();
	}
	public LabeledToggleAction( String name, String desc ) {
		super(name,desc);
		lis = new ArrayList<>();
	}
	public LabeledToggleAction( String name, String desc, boolean enabled ) {
		super( name, desc, enabled );
		lis = new ArrayList<>();
	}
	public LabeledToggleAction( Icon icon, String desc, boolean enabled ) {
		super( icon, desc, enabled );
		lis = new ArrayList<>();
	}
	
	static interface SelectChecker {
		public boolean isSelected();
		public void setSelected(boolean how);
	}

    public void setupToggleFor( final JCheckBoxMenuItem itm ) {
    	addActionListener((ActionEvent ev) -> {
			itm.setSelected( isSelected() );
			log.log(Level.FINE, "selecting: {0}", itm);
		});
    	chk = new SelectChecker() {
			@Override
    		public boolean isSelected() {
    			return itm.isSelected();
    		}
			@Override
    		public void setSelected( boolean how ) {
    			itm.setSelected(how);
    		}
    	};
    	itm.addActionListener((ActionEvent ev) -> {
			sel = true;
		});
    }

    public void setupToggleFor( final JToggleButton itm ) {
    	addActionListener((ActionEvent ev) -> {
			itm.setSelected( isSelected() );
			log.log(Level.FINE, "selecting: {0}", itm);
		});
    	chk = new SelectChecker() {
			@Override
    		public boolean isSelected() {
    			return itm.isSelected();
    		}
			@Override
    		public void setSelected( boolean how ) {
    			itm.setSelected(how);
    		}
    	};
    	itm.addActionListener((ActionEvent ev) -> {
			sel = true;
		});
    }

    public void setupToggleFor( final JRadioButton itm ) {
    	addActionListener((ActionEvent ev) -> {
			itm.setSelected( isSelected() );
			log.log(Level.FINE, "selecting: {0}", itm);
		});
    	chk = new SelectChecker() {
			@Override
    		public boolean isSelected() {
    			return itm.isSelected();
    		}
			@Override
    		public void setSelected( boolean how ) {
    			itm.setSelected(how);
    		}
    	};
    	itm.addActionListener((ActionEvent ev) -> {
			sel = true;
		});
    }

    public void setupToggleFor( final JCheckBox itm ) {
    	addActionListener((ActionEvent ev) -> {
			itm.setSelected( isSelected() );
			log.log(Level.FINE, "selecting: {0}", itm);
		});
    	chk = new SelectChecker() {
			@Override
    		public boolean isSelected() {
    			return itm.isSelected();
    		}
			@Override
    		public void setSelected( boolean how ) {
    			itm.setSelected(how);
    		}
    	};
    	itm.addActionListener((ActionEvent ev) -> {
			sel = true;
		});
    }
}