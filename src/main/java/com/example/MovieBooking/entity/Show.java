package com.example.MovieBooking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "shows",
        indexes = {
                @Index(name = "idx_show_movie", columnList = "movie_id"),
                @Index(name = "idx_show_screen", columnList = "screen_id"),
                @Index(name = "idx_show_start_time", columnList = "start_time")
        }
)
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"movie", "screen","showSeat"}) // Exclude relationships
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;


    //relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false) //it's contains FK movie_id in table
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    //here also we can avoid using cascade.ALL if we need records even if show is cancelled
    @OneToMany(mappedBy = "show", cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    private List<ShowSeat> showSeat=new ArrayList<>();
}