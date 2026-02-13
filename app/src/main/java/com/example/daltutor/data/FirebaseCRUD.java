package com.example.daltutor.data;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class FirebaseCRUD {

    private final FirebaseAuth auth;

    public FirebaseCRUD(){
        auth = FirebaseAuth.getInstance();
    }

    public FirebaseUser getUserRole(){
        return auth.getCurrentUser();
    }
}
