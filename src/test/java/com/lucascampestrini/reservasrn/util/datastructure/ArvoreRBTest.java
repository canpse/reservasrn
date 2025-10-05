package com.lucascampestrini.reservasrn.util.datastructure;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.*;
import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ArvoreRBTest {

    private ArvoreRB<KextendsComparable<?superK>, V> arvoreRB;

    @BeforeEach
    public void setup() {
        this.arvoreRB = new ArvoreRB<KextendsComparable<?superK>, V>();
    }

    @Test
    public void shouldCompile() {
        assertThat("Actual value", is("Expected value"));
    }
}
