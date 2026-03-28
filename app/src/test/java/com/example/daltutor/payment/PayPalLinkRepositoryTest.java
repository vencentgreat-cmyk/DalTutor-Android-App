package com.example.daltutor.payment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Unit tests for FirebasePayPalLinkRepository.
 */
@RunWith(MockitoJUnitRunner.class)
public class PayPalLinkRepositoryTest {

    private static final String TUTOR_ID = "tutor-123";
    private static final String EMAIL    = "tutor@paypal.com";

    @Mock private FirebaseDatabase  mockDb;
    @Mock private DatabaseReference usersRef;
    @Mock private DatabaseReference tutorRef;
    @Mock private DatabaseReference emailRef;

    private FirebasePayPalLinkRepository sut;

    @Before
    public void setUp() {
        when(mockDb.getReference("users")).thenReturn(usersRef);
        when(usersRef.child(TUTOR_ID)).thenReturn(tutorRef);
        when(tutorRef.child(FirebasePayPalLinkRepository.PAYPAL_EMAIL_KEY)).thenReturn(emailRef);
        sut = new FirebasePayPalLinkRepository(mockDb);
    }

    // savePayPalEmail
    @Test
    @Ignore("Implementation pending")
    public void savePayPalEmail_writesToCorrectPath() {
        sut.savePayPalEmail(TUTOR_ID, EMAIL, mock(PayPalLinkRepository.LinkCallback.class));
        verify(emailRef).setValue(eq(EMAIL), any());
    }

    @Test
    @Ignore("Implementation pending")
    public void savePayPalEmail_onSuccess_callsCallbackOnSuccess() {
        PayPalLinkRepository.LinkCallback callback = mock(PayPalLinkRepository.LinkCallback.class);
        ArgumentCaptor<DatabaseReference.CompletionListener> cap =
                ArgumentCaptor.forClass(DatabaseReference.CompletionListener.class);

        sut.savePayPalEmail(TUTOR_ID, EMAIL, callback);
        verify(emailRef).setValue(any(), cap.capture());
        cap.getValue().onComplete(null, emailRef);

        verify(callback).onSuccess();
    }

    @Test
    @Ignore("Implementation pending")
    public void savePayPalEmail_onFailure_callsCallbackOnFailure() {
        PayPalLinkRepository.LinkCallback callback = mock(PayPalLinkRepository.LinkCallback.class);
        DatabaseError dbError = mock(DatabaseError.class);
        when(dbError.toException()).thenReturn((DatabaseException) new Exception("write failed"));
        ArgumentCaptor<DatabaseReference.CompletionListener> cap =
                ArgumentCaptor.forClass(DatabaseReference.CompletionListener.class);

        sut.savePayPalEmail(TUTOR_ID, EMAIL, callback);
        verify(emailRef).setValue(any(), cap.capture());
        cap.getValue().onComplete(dbError, emailRef);

        verify(callback).onFailure(any());
    }

    // getPayPalEmail
    @Test
    @Ignore("Implementation pending")
    public void getPayPalEmail_whenEmailExists_returnsEmail() {
        PayPalLinkRepository.FetchEmailCallback callback =
                mock(PayPalLinkRepository.FetchEmailCallback.class);
        DataSnapshot snapshot = mock(DataSnapshot.class);
        when(snapshot.getValue(String.class)).thenReturn(EMAIL);
        ArgumentCaptor<ValueEventListener> cap = ArgumentCaptor.forClass(ValueEventListener.class);

        sut.getPayPalEmail(TUTOR_ID, callback);
        verify(emailRef).addListenerForSingleValueEvent(cap.capture());
        cap.getValue().onDataChange(snapshot);

        verify(callback).onResult(EMAIL);
    }

    @Test
    @Ignore("Implementation pending")
    public void getPayPalEmail_whenNoEmailSet_returnsNull() {
        PayPalLinkRepository.FetchEmailCallback callback =
                mock(PayPalLinkRepository.FetchEmailCallback.class);
        DataSnapshot snapshot = mock(DataSnapshot.class);
        when(snapshot.getValue(String.class)).thenReturn(null);
        ArgumentCaptor<ValueEventListener> cap = ArgumentCaptor.forClass(ValueEventListener.class);

        sut.getPayPalEmail(TUTOR_ID, callback);
        verify(emailRef).addListenerForSingleValueEvent(cap.capture());
        cap.getValue().onDataChange(snapshot);

        verify(callback).onResult(null);
    }

    @Test
    @Ignore("Implementation pending")
    public void getPayPalEmail_onDatabaseError_callsOnError() {
        PayPalLinkRepository.FetchEmailCallback callback =
                mock(PayPalLinkRepository.FetchEmailCallback.class);
        DatabaseError dbError = mock(DatabaseError.class);
        when(dbError.toException()).thenReturn((DatabaseException) new Exception("read failed"));
        ArgumentCaptor<ValueEventListener> cap = ArgumentCaptor.forClass(ValueEventListener.class);

        sut.getPayPalEmail(TUTOR_ID, callback);
        verify(emailRef).addListenerForSingleValueEvent(cap.capture());
        cap.getValue().onCancelled(dbError);

        verify(callback).onError(any());
    }
}