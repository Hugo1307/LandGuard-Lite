package io.github.hugo1307.landguard.config.data;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class DatabaseConfiguration {
    private String dbms;
    private String address;
    private int port;
    private String name;
    private String user;
    private String password;
}