package org.wonderly.swing.async;

import javax.swing.*;
import java.util.*;
import java.util.Collections;
import java.util.List;

/**
 *  This is an {@link AbstractListModel} subclass that also implements
 *  the {@link ComboBoxModel} interface.This allows the program to employ
 *  {@link Collections} provided operations such as <code>sort(List)</code>
 *  on the model to manage the ordering of the elements. 
 * 
 *  It also includes a {@link #setContents(Vector)} method that will allow 
 *  the list contents to be replaced instantaneously so that large 
 *  list manipulations don't show the user a bunch of consecutive insert 
 *  and delete operations that make the display flash.
 * 
 * @param <T> the type of object in the list
 */
public class AsyncListModel<T> 
		extends AbstractListModel<T> 
		implements ComboBoxModel<T> {

	protected volatile List<T> delegate = new ArrayList<T>();

	@Override
	public int getSize() {
		return delegate.size();
	}
	
	public AsyncListModel( List<T> conts ) {
		super();
		delegate = conts;
	}
	
	public AsyncListModel() {
		super();
	}

	public T get(int index) {
		if( index >= delegate.size() )
			return null;
		return delegate.get(index);
	}

	/**
	 *
	 * @return
	 */
	@Override
	public Object getSelectedItem() {
		return comboSel;
	}

	private volatile Object comboSel;
	@Override
	public void setSelectedItem( Object obj ) {
		comboSel = obj;
	}

	public void setContents( List<T> v ) {
		delegate = v;
		fireContentsChanged( this, 0, v.size()-1);
	}

	public List<T> getContents() {
		return delegate;
	}

	public int size() {
		return delegate.size();
	}

	public boolean isEmpty() {
		return delegate.isEmpty();
	}

	public Iterator<T> elements() {
		return delegate.iterator();
	}

	public boolean contains(T elem) {
		return delegate.contains(elem);
	}

	public int indexOf(T elem) {
		return delegate.indexOf(elem);
	}

	public int lastIndexOf(T elem) {
		return delegate.lastIndexOf(elem);
	}

	public T firstElement() {
		return delegate.get(0);
	}

	public T lastElement() {
		return delegate.get(delegate.size()-1);
	}

	public void set( int index, T obj ) {
		delegate.set(index, obj);
		fireContentsChanged(this, index, index);
	}

	public T remove(int index) {
		T v = delegate.remove(index);
		fireIntervalRemoved(this, index, index);
		return v;
	}

	public T add( int index, T obj ) {
		delegate.add( index, obj );
		fireIntervalAdded(this, index, index);
		return obj;
	}

	public boolean add(T obj) {
		int index = delegate.size();
		boolean v = delegate.add(obj);
		fireIntervalAdded(this, index, index);
		return v;
	}

	public boolean remove(T obj) {
		int index = indexOf(obj);
		boolean rv = delegate.remove(obj);
		if (index > 0) {
			fireIntervalRemoved(this, index, index);
		}
		return rv;
	}


	public void clear() {
		int index1 = delegate.size()-1;
		delegate.clear();
		if (index1 >= 0) {
			fireIntervalRemoved(this, 0, index1);
		}
	}

	public void removeRange(int fromIndex, int toIndex) {
		for(int i = toIndex; i >= fromIndex; i--) {
			delegate.remove(i);
		}
		fireIntervalRemoved(this, fromIndex, toIndex);
	}
	@Override
	public String toString() {
		return delegate.toString();
	}

	public boolean containsAll(Collection c) {
		return delegate.containsAll(c);
	}

	/**
	 *
	 * @param o
	 * @return
	 */
	@Override
	public boolean equals(Object o) {
		if( o instanceof AsyncListModel == false ) return false;
		return delegate.equals(o);
	}
	@Override
	public T getElementAt(int index) {
		return delegate.get(index);
	}
	@Override
	public int hashCode() {
		return delegate.hashCode();
	}

	public Iterator<T> iterator() {
		return delegate.iterator();
	}

	public ListIterator<T> listIterator() {
		return delegate.listIterator();
	}
	public ListIterator<T> listIterator(int index) {
		return delegate.listIterator( index );
	}

	public boolean retainAll(Collection<T> c) {
		return delegate.retainAll(c);
	}

	public List subList(int fromIndex, int toIndex) {
		return delegate.subList( fromIndex, toIndex );
	}

	public T[] toArray(T[] a) {
		return delegate.toArray(a);
	}
}