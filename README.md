# ME Transfer Terminal

An addon for Applied Energistics 2 (the GT New Horizons "Unofficial" version, Minecraft 1.7.10) that adds one part: the
**ME Transfer Terminal**.

If items are vanishing from your network and you can't figure out where they go, place this terminal on the network and
drop the item, fluid or essentia into its search slot. It lists every component that could move that stack: storage
buses, ME drives, ME chests, import and export buses, interfaces, formation and annihilation planes and replenishers,
on this network and on the networks connected to it. The components most likely to have moved the stack come first.

**Simulate Insertion** goes one step further: it asks the network where the stack would actually be stored right now and
shows how much each component would take.

## Requirements

- Minecraft 1.7.10 with Forge
- Applied-Energistics-2-Unofficial `rv3-beta-1104-GTNH` or newer
- A mixin loader. AE2 itself already needs one (UniMixins in GT New Horizons), so there is nothing extra to install.

Optional: with AE2FluidCraft installed its fluid interfaces, planes and stock replenisher are listed too, and with
GregTech 5 Unofficial its stocking input buses and hatches.

It has to be installed on both the server and the client.

## Recipe

Shapeless: ME Interface Terminal + ME Storage Bus + Logic Processor.

## If AE2 gets a Transfer Terminal of its own

The terminal started as a change to AE2 itself. If the AE2 you have installed already has a Transfer Terminal, this mod
notices at startup and turns itself off completely: it adds no item, no recipe and no hooks, and writes one line to the
log saying so. You can then remove it.

Terminals placed from this mod are a different item from AE2's, so they are not converted. Break them before you remove
the mod or update to such an AE2, or they disappear from the world.

## How it fits into an unmodified AE2

- Three small functions the terminal needs exist in AE2 only once its changes are merged there. For each one the mod
  checks by its signature whether the installed AE2 has it and otherwise runs its own copy
  (`transferterminal.compat.AE2Compat`).
- Simulate Insertion has to record where AE2 hands a stack to storage, which happens in the middle of AE2's storage
  routing. The mod hooks into that with two mixins. They are optional on purpose: if a future AE2 routes storage
  differently the game still starts, a self-test notices, and only the Simulate Insertion button is locked, with a
  tooltip explaining why.

## For mod authors

Machines of other mods can be listed in the terminal by registering an inspector during or after init:

```java
TransferTerminalApi.inspectors().register(MyMachine.class, machine -> TransferDescription.builder() /* ... */ .build());
```

An inspector returns `null` to leave a machine out. See `transferterminal.api` and the built-in inspectors in
`transferterminal.inspect` for examples.

## Building

```
./gradlew build          # jar in build/libs, runs the unit tests
./gradlew runClient      # dev client
./gradlew runServer      # dev server
```

The tests that need a running server (game tests and JUnit 5 tests in `src/functionalTest`) run with:

```
JAVA_TOOL_OPTIONS="-Dhorizonqa.mode=ci -Dhorizonqa.tests=transferterminal" ./gradlew runFunctionalTestServer
```

Start the game with `-Dtransferterminal.debug=true` to have the log say whether simulated inserts can be recorded.

The version comes from git tags.

## License

The terminal's code was moved here from a branch of Applied-Energistics-2-Unofficial and contains parts of Applied
Energistics 2, (c) 2013 - 2015 AlgorithmX2 et al, licensed under the LGPLv3. This mod is under the same license, see
[LICENSE.txt](LICENSE.txt).
