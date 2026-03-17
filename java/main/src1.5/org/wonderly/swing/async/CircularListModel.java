package org.wonderly.swing.async;

import org.wonderly.swing.event.*;
import java.util.*;
import javax.swing.event.ListDataListener;

/**
 *  This class provides a highspeed list model that is fixed
 *  size, and circular in nature.It subclasses the
  VectorListModel to use it for storage and dynamic
  resizeability.  The Other side of this model is the
  notion of maintaining a list of Objects and values
  that are not continuously reallocated.  The interface,
  {@link ElementLifeCycleManager} can be used to make
 *  this data item caching possible.
 *
 *  @author <a href="mailto:gregg.wonderly@pobox.com">Gregg Wonderly</a>.
 * @param <T>
 */
public class CircularListModel<T> extends AsyncListModel<T> {
	private volatile int h = 0; // head index
	private volatile int t = 0; // tail index
	private volatile int maxSize;
	private volatile boolean wrapped;
	private volatile ElementLifeCycleManager mgr;

	@Override
	public String toString() {
		String str = size()+"[";
		for( int i = 0; i < size(); ++i ) {
			Object obj = getElementAt(i);
			if( i != 0 )
				str += ", ";
			str += obj;
		}
		return str + "]";
	}

	@Override
	public void clear() {
		h=0;
		t=0;
		wrapped=false;
		super.clear();
	}

	public CircularListModel( ElementLifeCycleManager mgr, int max ) {
		super();
		this.mgr = mgr;
		setMaxSize( max );
	}

	public CircularListModel( int max ) {
		this(null, max);
	}

	public void setElementAt( T obj, int i ) {
		if( i >= maxSize )
			throw new ArrayIndexOutOfBoundsException( i+" > "+maxSize );
		i += h;
		i %= maxSize;
		if(wrapped) {
			if( mgr != null ) {
				mgr.freeElement( (LifeCycleElement)
					delegate.get(t) );
			}
			delegate.set( i, obj );
			fireIntervalRemoved(this, 0, 0);
			fireIntervalAdded(this, maxSize-1, maxSize-1);
		} else {
			super.set( i, obj );
		}
	}

	public final  void setMaxSize( int sz ) {
		if( h == 0 && t == 0 && !wrapped ) {
//			System.out.println("set size initially");
			maxSize = sz;
		} else {
			java.util.List<T> v = new ArrayList<>( sz );
			int cnt = 0;
			int mx = Math.min( sz, maxSize );
			int csz = wrapped ? maxSize : size();
			for( int i = (sz < csz) ? (csz-sz) : 0;
						i < csz && cnt++ < mx; i++ ) {
				v.add( getElementAt(i) );
			}
//				System.out.println( "new v: ("+maxSize+"->"+sz+"): "+v );
			setContents( v );
			wrapped = false;
			h = 0;
			t = Math.min( csz, sz );
			int oldsz = csz;
			int newsz = sz;
			maxSize = sz;
//				System.out.println( "h="+h+", t="+t+", maxSize="+maxSize );
			if ( oldsz > newsz) {
			    fireIntervalRemoved(this, newsz, oldsz-1);
			}
		}
	}

	@Override
	public  int getSize() {
		return wrapped ? maxSize : t;
	}

	@Override
	public  T getElementAt( int idx ) {
		if( !wrapped ) {
			if( idx < t-h )
				return super.getElementAt(h+idx);
		} else if (idx < maxSize) {
			return super.getElementAt((h+idx)%maxSize);
		}
		throw new IllegalArgumentException( idx+" >= "+getSize() );
	}

	@Override
	public boolean add( T obj ) {
		if( !wrapped ) {
			if( t < maxSize ) {
//				System.out.println( Thread.currentThread()+
//					": unwrapped: t="+t+", h="+h+", max: "+maxSize );
				// Must adjust count before adding so that events find the
				// right size.
				++t;
				return super.add( obj );
			}
			--t;
			wrapped = true;
		}
		if( wrapped ) {
			h = (h+1) % maxSize;
			t = (t+1) % maxSize;
			if( mgr != null ) {
				mgr.freeElement( (LifeCycleElement)
					delegate.get(t) );
			}
			delegate.set( t, obj );
//				System.out.println( "wrapped: t="+t+", h="+h );
			fireIntervalRemoved(this, 0, 0);
			fireIntervalAdded(this, maxSize-1, maxSize-1);
//				fireContentsChanged(this, 0, maxSize-1);
		}
		return true;
	}

	@Override
	public void addListDataListener(ListDataListener l) {
		throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
	}

	@Override
	public void removeListDataListener(ListDataListener l) {
		throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
	}
}