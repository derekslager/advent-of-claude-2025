Run benchmark.py and use its output to guide optimization. In
particular, look for anomalous performnace results. For example, if
the runtime for a particular day is much slower in Ruby than in
JavaScript, that's anomalous (because both have generally similar
performance properties normally). Using that as a guide, optimize the
code to reduce total runtime and give each language a fair shake.

Ensure that you test optimizations and ensure that the time has
meaningfully decreased (and we don't just "win" because of
noise/randomness).
