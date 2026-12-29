package org.wonderly.swing;

import java.lang.reflect.Method;
import java.security.AccessControlContext;
import javax.security.auth.Subject;

/**
 *  Finds the current Subject on any Java version.  Java 18 added
 *  Subject.current() and Java 24 stopped supporting Subject.getSubject(),
 *  so neither call works everywhere.  Subject.current() is looked up by
 *  name so that this still compiles for, and runs on, older versions.
 */
class CurrentSubject {
	static Subject get( AccessControlContext ctx ) throws Exception {
		Method current;
		try {
			current = Subject.class.getMethod( "current" );
		} catch( NoSuchMethodException ex ) {
			// Before Java 18
			return Subject.getSubject( ctx );
		}
		return (Subject)current.invoke( null );
	}
}
