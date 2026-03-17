/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.wonderly.swing;

import java.awt.Component;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import javax.swing.*;
import javax.swing.text.TextAction;

class JMenuManagerContext {
	JComponent mbar;
	JMenu menu;
	JMenuItem item;
	JCheckBoxMenuItem cb;
	ButtonGroup grp;
	Component last;
	JRadioButton rb;
	JPopupMenu popup;
	
	public JMenuManagerContext() {
	}
	public JMenuManagerContext( JMenuManagerContext old ) {
		this();
		this.mbar = old.mbar;
		this.menu = old.menu;
		this.item = old.item;
		this.cb = old.cb;
		this.rb = old.rb;
		this.grp = old.grp;
		this.last = old.last;
		this.popup = old.popup;
	}
}
/**
 *
 * @author gregg
 */
public class JMenuManager extends JMenuManagerContext {
	Stack<JMenuManagerContext> contexts;
	Map<String,Map<String,Component>> menuset;
	Map<String,Component> comps;

	public JMenuManager push() {
		JMenuManagerContext ctx = new JMenuManagerContext(this);
		contexts.push( ctx );
		menuset = new HashMap<>();
		comps = new HashMap<>();
		return this;
	}

	public JMenuManager pop() {
		setContext( contexts.pop() );
		return this;
	}

	public JMenuManager setKey( String key ) {
		comps.put(key, last);
		return this;
	}

	public Component get(String key) {
		return comps.get(key);
	}

	private void setContext(JMenuManagerContext old ) {
		this.mbar = old.mbar;
		this.menu = old.menu;
		this.item = old.item;
		this.cb = old.cb;
		this.grp = old.grp;
		this.last = old.last;
		this.popup = old.popup;
	}
	public JMenuManager( JMenuBar bar ) {
		super();
		mbar = bar;
		last = bar;
		contexts = new Stack<>();
	}	
	public JMenuManager( JPopupMenu menu ) {
		super();
		this.popup = menu;
		mbar = menu;
		last = menu;
		contexts = new Stack<>();
	}
	public static JMenuManager CreateMenuBar() {
		return new JMenuManager(new JMenuBar() );
	}
//	public void popMenu() {
//			menu = menus.pop();
//	}
	private JMenu pushToMenu( JMenu m ) {
//			if( menu != null ) {
//				menus.push( menu );
//			}
		last = menu = m;
		return m;
	}
	public JMenuManager add( String name ) {
		mbar.add( pushToMenu( new JMenu(name) ));
		return this;
	}
	public JMenuManager addMenu( String name ) {
		if( menu != null ) menu.add( pushToMenu( new JMenu(name) ));
		else popup.add( pushToMenu( new JMenu(name) ));
		return this;
	}
	public JMenuManager inButtonGroup() {
		if( grp == null ) {
			grp = new ButtonGroup();
		}
		grp.add((AbstractButton)last);
		return this;
	}
	public JMenuManager select() {
		((AbstractButton)last).setSelected(true);
		return this;
	}
	public JMenuManager addCheckboxItem( String name ) {
		menu.add( cb = new JCheckBoxMenuItem(name) );
		last = cb;
		if( grp != null ) grp.add(cb);
		rb = null;
		return this;
	}
	public JMenuManager addRadioItem( String name ) {
		if( menu != null ) menu.add( rb = new JRadioButton(name) );
		else popup.add( rb = new JRadioButton(name) );
		last = rb;
		if( grp != null ) grp.add(rb);
		cb = null;
		return this;
	}
	
	private javax.swing.text.TextAction fillAction( javax.swing.text.TextAction action, int key, String text) {
      action.putValue(AbstractAction.ACCELERATOR_KEY,
              KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
      action.putValue(AbstractAction.NAME, text);
      return action;
	}

	public JMenuManager addAction( javax.swing.text.TextAction act, int key, String text ) {
		JMenuItem m;
		if( menu != null )  menu.add( m = new JMenuItem( fillAction( act, key, text )));
		else popup.add( m = new JMenuItem( fillAction( act, key, text )));
		last = m;
		return this;
	}
	public JMenuManager addItem( String name ) {
		if( menu != null ) menu.add( item = new JMenuItem(name) );
		else popup.add( item = new JMenuItem(name) );
		last = item;
		return this;
	}
	public JMenuManager addItem( Action act ) {
		if( menu != null ) menu.add(item = new JMenuItem(act) );
		else popup.add(item = new JMenuItem(act) );
		last = item;
		return this;
	}
	public JMenuManager addItem( Component comp ) {
		if( menu != null ) menu.add( last = comp );
		else popup.add( last = comp );
		last = comp;
		return this;
	}
	public JMenuManager addItem( JPopupMenu pop ) {
		if( menu != null ) menu.add(popup = pop);
		else popup.add(popup = pop);
		last = popup;
		return this;
	}
	public JMenuManager addItem( Component comp, Object constraints ) {
		if( menu != null ) menu.add(last = comp, constraints);
		else popup.add(last = comp, constraints);
		last = comp;
		return this;
	}
	public JMenuManager addItem( Component comp, int idx ) {
		if( menu != null ) menu.add(last = comp, idx);
		else popup.add(last = comp, idx);
		last = comp;
		return this;
	}
	public JMenuManager addItem( String name, Component comp) {
		if( menu != null ) menu.add(name, last = comp);
		else popup.add(name, last = comp);
		last = comp;
		return this;
	}
	public JMenuManager addItem( Component comp, Object constraints, int idx ) {
		if( menu != null ) menu.add(last = comp, constraints, idx);
		else popup.add(last = comp, constraints, idx);
		last = comp;
		return this;
	}
	public JMenu lastMenu( ) {
		return menu;
	}
	public AbstractButton lastItem() {
		if( last instanceof AbstractButton )
			return (AbstractButton)last;
		return null;
	}
	public JMenuManager onAction( Action act ) {
		if( last instanceof AbstractButton ) {
			((AbstractButton)last).addActionListener( act );
		}
		return this;
	}
	public JMenuManager onAction( ActionListener act ) {
		if( last instanceof AbstractButton ) {
			((AbstractButton)last).addActionListener( act );
		}
		return this;
	}
	public Component lastComponent( ) {
		return last;
	}
	public ButtonGroup lastGroup( ) {
		return grp;
	}
	public JPopupMenu lastPopup( ) {
		return popup;
	}
	public JMenuManager under( MenuManagerAction act ) {
		push();
		act.customize( this );
		pop();
		return this;
	}
	public JMenuManager icon( Icon ic ) {
		item.setIcon(ic);
		return this;
	}
	public JMenuManager shortcut(  int keycode, int modifiers ) {
		item.setAccelerator(KeyStroke.getKeyStroke(keycode, modifiers));
		return this;
	}
	public JMenuManager shortcut(  char key, int modifiers ) {
		item.setAccelerator(KeyStroke.getKeyStroke(key, modifiers));
		return this;
	}
	public JMenuManager shortcut(  char key ) {
		item.setAccelerator(KeyStroke.getKeyStroke(key));
		return this;
	}
	public JMenuManager shortcut( Character key, int modifiers ) {
		item.setAccelerator(KeyStroke.getKeyStroke(key, modifiers));
		return this;
	}
	public JMenuManager addSeparator() {
		if( menu != null ) menu.addSeparator();
		else popup.addSeparator();
		return this;
	}
	public JMenuManager withButtonGroup(MenuManagerAction act) {
		push();
		grp = new ButtonGroup();
		act.customize(this);
		pop();
		return this;
	}

	public JMenuManager onSelected( ActionListener lis  ) {
		if( cb != null ) cb.addActionListener(lis);
		else item.addActionListener(lis);
		return this;
	}

	public JMenuManager onEvent( ComponentListener lis  ) {
		last.addComponentListener(lis);
		return this;
	}
	public JMenuManager onEvent( FocusListener lis  ) {
		last.addFocusListener(lis);
		return this;
	}
	public JMenuManager onEvent( HierarchyBoundsListener lis  ) {
		last.addHierarchyBoundsListener(lis);
		return this;
	}
	public JMenuManager onEvent( HierarchyListener lis  ) {
		last.addHierarchyListener(lis);
		return this;
	}	
	public JMenuManager onEvent( InputMethodListener lis  ) {
		last.addInputMethodListener(lis);
		return this;
	}	
	public JMenuManager onEvent( KeyListener lis  ) {
		last.addKeyListener(lis);
		return this;
	}	
	public JMenuManager onEvent( MouseListener lis  ) {
		last.addMouseListener(lis);
		return this;
	}	
	public JMenuManager onEvent( MouseMotionListener lis  ) {
		last.addMouseMotionListener(lis);
		return this;
	}
	public JMenuManager onEvent( MouseWheelListener lis  ) {
		last.addMouseWheelListener(lis);
		return this;
	}
	public JMenuManager onEvent( PropertyChangeListener lis  ) {
		last.addPropertyChangeListener(lis);
		return this;
	}
	public JMenuManager onEvent( String propName, PropertyChangeListener lis  ) {
		last.addPropertyChangeListener(propName, lis);
		return this;
	}
}

	
