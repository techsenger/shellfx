# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Techsenger ShellFX is a Java/JavaFX platform for building applications structured as a tree of MVVM
(Model-View-ViewModel) components (window, tab, area, page, dialog, popup), each with its own lifecycle and
config. It is built on top of [PatternFX](https://github.com/techsenger/patternfx) (`patternfx-mvvm`,
`patternfx-core`), which provides the underlying MVVM component/tree machinery. Don't propose bringing in an
outside state-management framework (StateFX or otherwise) beyond what `patternfx-mvvm` and plain JavaFX
properties already provide.

Requires Java 25 and JavaFX 26. Multi-module Maven build, parent POM inherits from `com.techsenger.maven.root`.

## Language

Everything in the project is written in English — README, documentation, Javadoc, code comments, commit
messages, etc. Always — regardless of what language the conversation with the assistant happens in.

## Scope of work

It is strictly forbidden to operate outside the project directory. This applies absolutely, to every kind
of operation — including read-only ones like `find` or search/grep — not just edits.

The only exception: the developer may explicitly name a directory outside the project directory for a
specific task. In that case, work must stay confined to the project directory plus exactly the
directory/directories the developer named — nothing else. Proactively suggesting or using any other
outside directory on your own is strictly forbidden.

If some source you need isn't in an allowed directory, ask the developer where to find it — never search
the rest of the machine for it on your own.

## Module Layout

Modules and their dependency direction (all depend on `shellfx-material`, which depends only on `shellfx-base`,
the UI-free foundation with no in-repo dependencies; `core` builds on both):

```
base      (no UI: `base.registry`, `base.registrar`, `base.i18n`; no in-repo dependencies)
material  (base UI elements, depends on base)
  ├── core      (depends on base; Shell, Window, Tab, Page, Dialog, Popup, registries, settings)
  ├── shared    (depends on core; FindBase/FindPanel, NavigationHistory used by other modules)
  ├── layout    (depends on core, shared; TabHost, DockHost, PageHost, TreePageHost)
  ├── dialogs   (depends on core, shared; AlertDialog, NameValueDialog, text, progress and color chooser dialogs)
  ├── devtools  (depends on core, shared, dialogs, layout; component-tree/scene-graph inspectors)
  ├── icons     (depends on material; Material Design Icons font + stylesheets)
  ├── demo      (depends on everything; showcase app, not published — see publishing.plugin.exclusions)
  ├── storage-base   (depends on base; file-storage API, no UI: `FileStorage`, `StorageFile`, `async`, `spi`: the
  │                   services that contribute storages, `registries`: the file storage registry that collects them)
  ├── storage-system (depends on storage-base, material; storages of the local machine and their `StorageService`)
  ├── storage-recent (depends on storage-base, material; the storage of recently used files)
  ├── storage-bookmark (depends on storage-base, material; the storage of the bookmarks of the user)
  ├── storage-ui     (depends on storage-base, material, core, shared, dialogs; icons, styles and table helpers for
  │                   files, LocationBar, PlacesArea, the file and directory choosers over `AbstractChooserDialog`,
  │                   the bookmark dialogs)
  └── storage-icons  (depends on material, icons; stylesheets with the icons of files and storages, optional like
                     the rest of storage)
```

Every module is a JPMS module (`module-info.java` under `src/main/java`); when adding a new public package,
remember to add both the `exports` (and `opens` for CSS/FXML-loaded packages) in `module-info.java`.

## Commands

```
mvn clean install                   # build all modules (runs Checkstyle automatically via parent POM)
cd shellfx-demo && mvn javafx:run   # run the demo app (debugger settings are in shellfx-demo/pom.xml)
mvn test -pl shellfx-material       # run tests for a single module
mvn test -pl shellfx-material -Dtest=ColumnListViewTest   # run a single test class
```

Checkstyle runs as part of `mvn install`/`mvn verify` (results land in `target/checkstyle-result.xml` per
module) — a build failure may be a style violation, not just a compile error.

Only some modules currently have tests: `shellfx-material`, `shellfx-layout`, `shellfx-storage-system`. UI tests that
need a real `Stage` (e.g. `shellfx-material/.../column/*Test.java`) run headless via
`glass.platform=Headless` + `prism.order=sw`, started once through a shared `FxTestSupport`/`FxPlatform.start()`
helper and executed on the FX Application thread with `FxPlatform.runLaterAndWait`. When such a test asserts on
measured geometry, a real AtlantaFX user-agent stylesheet must be applied first, otherwise CSS `-color-*`
lookups silently fall back to defaults and mask regressions.

## Architecture: components

- **Component tree + scene graph are two parallel hierarchies.** Every component addition/removal must be
  reflected in both. Removing a node from the JavaFX scene graph without removing it from the component tree
  leaks memory. DevTools (`shellfx-devtools`) can inspect both trees live.
- **Lifecycle is explicit and developer-controlled.** Component init/deinit happens in `Composer` methods, not
  automatically — see Naming Convention below.
- **Core interfaces vs. base implementations.** Each component is an interface + a default `Abstract*`
  implementation (e.g. `ShellView` interface backing `Shell`). Code should reference the interface, not the
  concrete class, matching the platform's own convention (`ShellView`, not `DefaultShellView`).
- **ViewModel is a Port.** Every `*ViewModel<C>` interface extends both a `patternfx-mvvm` interface
  (`ChildViewModel`/`ParentViewModel`/etc.) and the component's own `*Port` interface (e.g. `WindowViewModel<C>
  extends ChildViewModel<C>, WindowPort`) — anything declared on the Port is automatically part of the
  ViewModel's contract too. When deciding whether to promote a member from a concrete `Abstract*ViewModel` onto
  its Port: only promote what is already `public` on the ViewModel, mirror its exact shape (readonly vs.
  writable, single value vs. `ObservableList`) as-is, then add `@Override` on the implementation — don't invent
  new visibility or reshape it while promoting.
- **Another component is used through its view or its port, never its ViewModel.** Once a component is created
  (by a factory or by hand), other code adds it through its view and then works with it through its port:
  `XxxPort port = view.getViewModel();` — `getViewModel()` only to take the port, never to keep or call the
  ViewModel itself. A ViewModel is touched only by its own component (its View and Composer) and by the code that
  builds it by hand before `initialize()`. A control provider counts as a part of the View it is initialized with:
  its control is put into that view, so it works with `view.getViewModel()` directly, as the View does, and the
  members it needs are `public` on the ViewModel without being promoted onto the Port. This holds only for the view
  the provider is initialized with: any other component (the focused one, the selected tab, any component the
  control finds itself) is used only through its view or its Port, never through its ViewModel.
- **Menu system.** UI is composed from a tree of slots (`shellfx-material.slot`): `Slot<V>` is the interface,
  `AbstractSlot` the base class, and the kind of a slot is its class (`MenuBarSlot`, `MenuSlot`, `ContextMenuSlot`,
  `ToolBarSlot`, `GroupSlot<V, C>`). Slots are immutable identities with no children, declared once as constants;
  the tree is built in `SlotRegistry` (`register(parent, position, child)`, overloaded by the slot classes so that
  only a menu bar → menus, a menu / context menu → groups of menu items, a tool bar → groups of controls and a
  group → nested menus compile), and `ControlRegistry` binds the providers of controls to the slots:
  `register(slot, factory)` for a menu bar, a menu, a context menu, a tool bar and a group (a `ControlGroup<C>` from `shellfx-material`, which a
  builder fills with the controls of the group, replacing whatever the provider put there; a group without a provider
  is left out) and `register(group, position, factory)` for a leaf (a menu item) in a group. The
  `ControlProviderFactory` creates a `ControlProvider` (interface: `initialize(view)`/`getControl()`/
  `deinitialize(view)`/`getSlot()`; base class `SimpleControlProvider` whose lifecycle methods throw on a repeated call, so an override
  calls `super` first, and
  `SimpleGroupProvider` for a plain group) per build; a builder takes the view first and the slot second and
  returns `Controls<V, R>` (the root control plus all initialized providers, root first), and the owner of the root
  calls `deinitializeAll(view)` on it (once: providers are one-shot, initialized and deinitialized once and never
  reused). Both registries support
  plugin-style dynamic (un)registration in any order, and neither assembles a control. `AbstractSlotRegistrar` and
  `AbstractControlRegistrar` (over `AbstractRegistrar<R>`) wrap them for plugins; a plugin has
  one registrar of each kind per component it registers into, named after that component (`XSlotRegistrar`,
  `XControlRegistrar`), not one per plugin; `RegistrarManager` registers a plugin's registrars in order and withdraws
  them in the reverse order. The base classes (`Registrar`, `AbstractRegistrar`, `RegistrarManager`) live in
  `base.registrar` (module `shellfx-base`); the registrars of the concrete registries
  (`AbstractSlotRegistrar`, `AbstractControlRegistrar`) live in `core.registrars`, mirroring `base.registry` and
  `core.registries`.
  `ControlBuilder` assembles the final menu tree or a `ToolBar` (from its groups, or returns the `ControlGroup`s of a
  tool bar slot) from both registries.
  The menu controls are plain JavaFX (`Menu`, `MenuItem`...) created and owned by their providers: a control keeps
  its own `visible`/`disable` state up to date (a provider binds it to the state of the focused component and unbinds
  it in `deinitialize`) and sets its own action, so a disabled item reacts neither to a click nor to an accelerator.
  A menu decides its own visibility; `DynamicMenu` and `DynamicContextMenu` (`shellfx-material.menu`) are the
  ready-made menus that hide themselves when none of their items is visible (`DynamicMenu` binds its `visible`, which
  is kept actual all the time and cannot be set; `DynamicContextMenu` is checked when it is about to be shown). A
  provider adds its own `ObservableValue<Boolean>` condition with `addVisibleCondition` in `initialize` and removes
  the same object in `deinitialize` (keep it in a field: every `map`/`flatMap` call creates a new one); the menu is
  visible while it has a visible item and all conditions are true.
  `GroupCollapser`
  (independent of `ControlRegistry` and `ControlBuilder`) is installed by the dynamic menus themselves, or by a
  provider of a plain `Menu`/`ContextMenu`, and only hides the separators around empty sections when the menu is
  about to be shown; `ControlBuilder` does not change the behavior of the controls. Each `build*` call has two passes -
  the first plans what to build (nothing that would be left out is created, so every
  provider in the result has its control in the built tree), the second creates and initializes the providers - and
  logs two trees: the built one at debug level and the defects of the registrations (a group or a menu without a
  provider, controls of a group put nowhere, equal positions) at warning level with only the places that lead to
  them, followed by the paths to the warnings of the built tree; the report is `SlotTreeLogger`, kept by the
  `SlotTree` of the build.
  `Shell` tracks the focused component via `Scene#focusOwnerProperty()` and exposes it as
  `ShellView.Composer#focusedProperty()`. It does not choose a current component for the menu: a menu control that
  depends on a component finds the component itself (the focused one, the selected tab and so on) and observes its
  view or its port. A component that should focus on click of an empty area must call `requestFocus()` explicitly.
- **Windows.** `Window` comes in `NESTED` (managed by `WindowManager`, hosted inside a `HostWindow` or
  `HostTab`) and `TOP_LEVEL` (own OS `Stage`) variants, both accessed through the same API — dialogs/wizards
  built on `Window` work unmodified in either mode.
- **DockHost** (in `shellfx-layout`) has a whole-tree API (`ModelNode`/`GroupNode`/`AreaNode` built via
  `ModelNodeBuilder`, applied/captured via `Composer#applyModel`/`captureModel`) for full layout
  construction/restoration, and a partial-tree API (anchors resolved live via `Composer#getModelNode(AreaView)`)
  for incremental runtime changes (add-next-to, replace, remove, user-driven docking).

## Architecture: ViewModel state

The **ViewModel is the source of truth** for a component's state, exposed as JavaFX properties that the View
binds to directly. Every ViewModel property falls into one of three shapes:

1. **Read and written from outside, fully owned by the ViewModel** (nothing else can change it
independently): a plain `Property`, exposed as three public methods — `xProperty()`, `getX()`, `setX()`:

```java
// ViewModel
private final ObjectProperty<Foo> foo = new SimpleObjectProperty<>();

public ObjectProperty<Foo> fooProperty() {
    return this.foo;
}

public Foo getFoo() {
    return this.foo.get();
}

public void setFoo(Foo foo) {
    this.foo.set(foo);
}
```

2. **Read only from outside, fully owned by the ViewModel:** a `ReadOnlyObjectWrapper` backing field,
exposed as two public methods — `xProperty()`, `getX()`:

```java
// ViewModel
private final ReadOnlyObjectWrapper<Foo> foo = new ReadOnlyObjectWrapper<>();

public ReadOnlyObjectProperty<Foo> fooProperty() {
    return this.foo.getReadOnlyProperty();
}

public Foo getFoo() {
    return this.foo.get();
}

ReadOnlyObjectWrapper<Foo> fooWrapper() {
    return this.foo;
}

```

3. **Read only from outside, with a request setter — for state a View or the platform owns, not the
ViewModel (the `wrapper`/`source` naming pattern, its setter marked `@RequestSetter`).** Some ViewModel
state isn't decided by the ViewModel itself — it's decided by the real widget or the OS (a window's
width/height/x/y, maximized/minimized, a `TableView`'s selection) — and the *requested* value and the
*actual* value can legitimately diverge (the platform clamps, ignores, or rejects the request). This is why
real JavaFX's own `Window#widthProperty()` is `ReadOnlyDoubleProperty` with a separate best-effort
`setWidth(double)`, not a plain `DoubleProperty`. For this kind of state:

- Expose it as a `ReadOnly*Property` on the Port/ViewModel — never a plain writable `Property`. A writable
  property lets a caller write an optimistic value straight in; if the platform then silently rejects the
  request (no compensating change event fires, because nothing about the real state actually changed), that
  optimistic value sits there being wrong forever — a "lying property," which is worse than the
  two-way-binding reentrancy problem it might look like it's avoiding.
- Back it with a `ReadOnly*Wrapper` field, and add a package-private `xWrapper()` accessor — documented as a
  framework contract ("written directly by the View... direct invocation by user code results in undefined
  behavior") — that the paired View `.bind()`s straight to the real widget/`Stage` property. When there is no
  independent widget truth to bind to at all (confirmed only asynchronously, e.g. by a manager after it
  finishes an operation), the View instead writes the wrapper directly, once, at the point the real outcome
  is known.
- Give the public setter (`setWidth`, `setSelectedItem`, ...) a matching package-private `xSource()`
  accessor returning an `ObservableSource<T>`. The setter only calls `xSource.next(value)` — it never touches
  the wrapper itself. The View subscribes to `xSource()` and performs the real widget/platform call; the
  outcome flows back solely through the wrapper. This keeps exactly one writer per property in each
  direction, so there's no reentrancy/cycle to guard against and no way to bypass whatever side effect the
  request needs to trigger. Annotate the setter itself with `@RequestSetter`, marking it as best-effort rather
  than a guaranteed state change.
- Don't reach for `wrapper`/`source` for state the ViewModel fully owns itself, even if its setter carries a
  side effect or validation (a derived flag to update, a check that throws) — as long as the setter is the
  *only* way in, a plain `Property` is correct and a `ReadOnly` wrapper only makes the API harder to use for
  no safety benefit. Reserve `wrapper`/`source` for state a second, independent party (the View, the
  platform) can also change out from under the ViewModel.
- **Naming applies uniformly, with or without a paired wrapper.** A command source with no matching
  `ReadOnly*Wrapper` at all (e.g. a ViewModel unconditionally telling the View "re-render this now," with no
  independent "actual" value to diverge from) is still named `<action>Source`, with a same-named accessor
  `<action>Source()` — never `request<Verb>`/`getRequest<Verb>()`.

```java
// ViewModel
private final ReadOnlyObjectWrapper<Item> selectedItem = new ReadOnlyObjectWrapper<>();

private final ObservableSource<Item> selectedItemSource = new SimpleObservableSource<>();

public ReadOnlyObjectProperty<Item> selectedItemProperty() {
    return this.selectedItem.getReadOnlyProperty();
}

public Item getSelectedItem() {
    return this.selectedItem.get();
}

@RequestSetter
public void setSelectedItem(Item item) {
    this.selectedItemSource.next(item);
}

ReadOnlyObjectWrapper<Item> selectedItemWrapper() {
    return this.selectedItem;
}

ObservableSource<Item> selectedItemSource() {
    return this.selectedItemSource;
}
```

```java
// View
viewModel.selectedItemWrapper().bind(this.table.getSelectionModel().selectedItemProperty());
viewModel.selectedItemSource().addListener((item) -> {
    if (item == null) {
        this.table.getSelectionModel().clearSelection();
    } else {
        this.table.getSelectionModel().select(item);
    }
});
```

4. **Collections fully owned by the ViewModel:** an `ObservableList`/`ObservableSet`/`ObservableMap` follows
the same read-only-from-outside idea without needing a wrapper at all: keep a private modifiable collection,
expose an unmodifiable view over it to the View (`FXCollections.unmodifiableObservableList(...)`) — callers
observe structural changes directly — and, if a subclass needs to mutate the collection itself, expose the
modifiable collection to subclasses through a `protected` accessor rather than widening the public one.

## Architecture: component params

`XxxParams` carries the initial values of a component. A component extends the `ComponentParams` of `patternfx-mvvm`.

- **Immutable after validation.** A component validates its params and marks them validated in its constructor. Values
  are passed through the constructor; a setter is the exception, and every setter starts with `checkNotValidated()`.
  A setter that takes a collection keeps a copy of it (`List.copyOf`).
- **No duplicated state.** A ViewModel doesn't copy an immutable value of its params into a field. It overrides
  `getParams()` to narrow the type and reads `getParams().getFoo()`, directly or through its own `getFoo()`. A value
  used often may get a private accessor (`getContextAccess()`), not a field.
- **Params stay inside the ViewModel.** Neither the View nor the Composer sees them: a View that needs `Foo` calls
  `viewModel.getFoo()`. A component never passes its params on, each child gets its own.
- **What may be a field.** State that the params only initialize and that changes later (a `Property`, an
  `ObservableList`), an object the ViewModel creates itself (a default provider when the params give none), and the
  result of a lookup that must stay the same instance (a storage a listener is removed from).
- **Constructor order.** A subclass takes the parameters it passes to its parent first, in the order of the parent,
  and appends its own. Among the own parameters of a level the config comes first, then the context (or the value
  taken from it), then the rest. So the context follows the config where `WindowParams` introduces it, and comes later
  where a subclass of `AreaParams` or `TabParams` adds it.
- **Values of the context.** A class that needs one value of the shell context takes that value; a class that needs two
  or more takes the whole `ShellContext`/`ShellContextAccess` (or its storage extension).

## Architecture: component config

State that must survive between sessions (window size, find texts, column layout) lives in a config, not in
PatternFX — PatternFX has no persistence. Configs replaced the former `*History` classes; don't reintroduce them.

- **A config is a plain POJO.** It extends `AbstractConfig` (`shellfx-core`, package `config`), is `Serializable`
  and contains no logic. Every class in a config tree declares its own
  `@Serial private static final long serialVersionUID = 1L;` — it isn't inherited, and without it adding a field
  makes existing files unreadable. Defaults go into the config's constructor: a constructor doesn't run when a
  config is read from a file, and a field added after the file was written reads back as the Java zero value.
  Name configs `[UniqueName][Role]Config` (`ChooserDialogConfig`). A parent config creates its child configs
  eagerly (`DockHostConfig` holds its `SideBarConfig`s, `DevToolsTabDockConfig` holds the tab configs).
- **Persistence.** `ConfigManager` keeps configs by class or by component UUID; `DefaultConfigManager` takes a
  `ConfigData` and the code that created it saves that object back, for example with `FileStore` (`restore()`/`save()`,
  a factory of the data, `IOException` on failure; the data is a `StoreData`, and empty data deletes the file).
  `new DefaultConfigManager(new ConfigData())` is for tests and the demo.
- **Params.** The config is always the first constructor argument and there is no setter. A required config is a
  non-null parameter checked with `Objects.requireNonNull(getConfig())` in `validate()`; an optional one is
  `@Nullable` and callers pass `null`. A `Params` subclass with its own config type overrides `getConfig()` with a
  covariant return type (the cast in the override is accepted instead of generics), and so does its ViewModel.
- **ViewModel.** `AbstractAreaViewModel`, `AbstractTabViewModel` and `AbstractWindowViewModel` expose the config of
  their params through a `protected` `getConfig()`. From `postInitialize()`, only when the config isn't `null`, they
  call `loadStateFromConfig()` (copy config values into the ViewModel state) and then `observeStateForConfig()`
  (listeners that write every change into the config and call `notifyListeners()` right away, not at
  deinitialization). Subclasses override both hooks and call `super`. Listeners are added after loading, so
  loading doesn't write back.
- **Child components.** A parent passes the matching part of its config to the child's `Params`
  (`getViewModel().getConfig().getDockHost()`), instead of looking it up in the `ConfigManager`.
- **DevTools.** The component inspector shows a component's config class. It reads the protected `getConfig()`
  reflectively, which is why `shellfx-core` opens `area`, `tab` and `window` to the devtools module only.

## Nullability

Types use `com.techsenger.annotations.Nullable`/`@Unmodifiable`; NullAway is enforced at compile time
(`OnlyNullMarked` mode) — only annotate/guard packages that are explicitly null-marked, don't add blanket
null checks elsewhere.

## Member ordering

Not caught by Checkstyle (no `DeclarationOrder` module in the config) — must be applied by hand on every
edit, not just when writing new files.

Within a class/interface, members are sorted by three nested keys, each answering a different question and
breaking ties in the one before it:

1. **Scope — static vs. instance.** Does this member belong to the class or to the object? All static
   members form one block, placed entirely before all instance members. This is absolute — e.g. a
   `private static` method is placed above a `public` constructor, because scope outranks visibility.
2. **Role — types → fields → (constructors →) methods.** This is a dependency order, not an arbitrary
   bucket: nested types define the vocabulary that fields are declared with, fields hold the state that
   methods/constructors operate on. So within the static block: nested static types → static fields →
   static methods. Within the instance block: nested instance types → instance fields → constructors →
   instance methods.
3. **Visibility — `public` → `protected` → package-private → `private`.** Within one role (e.g. "instance
   methods"), the public contract comes before implementation detail.

So the full sequence in one class is: static nested types (public→private) → static fields
(public→private) → static methods (public→private) → nested instance types (public→private) → instance
fields (public→private) → constructors (public→private) → instance methods (public→private).

**Field grouping, within one role+visibility bucket.** The three criteria above leave ties: in a `Port` or
`ViewModel` interface/class, `getX()`/`isX()`, `setX()`, and `xProperty()` for the same field are normally
all `public` instance methods, so nothing above orders them relative to each other or to the next field's
trio. **When they share the same access modifier, group them by field** instead of batching all getters,
then all setters, then all property accessors as three separate blocks — `getX()` → `setX()` (if present) →
`xProperty()` (if present), then move on to the next field's trio:

```java
double getWidth();

ReadOnlyDoubleProperty widthProperty();

double getHeight();

ReadOnlyDoubleProperty heightProperty();
```

not

```java
double getWidth();

double getHeight();

ReadOnlyDoubleProperty widthProperty();

ReadOnlyDoubleProperty heightProperty();
```

Field order otherwise follows whichever order is already established (typically the backing fields'
declaration order in the concrete `XxxViewModel`).

If the field's methods don't share one access modifier — e.g. a `wrapper()`/`source()` pair is
package-private while `getX()`/`xProperty()` are public (see the `wrapper`/`source` pattern above), or a
setter is `protected` while its getter is `public` — visibility still wins: keep each method in its own
visibility block, don't pull a lower-visibility method up next to a public one just to keep the trio
together. The package-private `xWrapper()`/`xSource()` pair still groups with each other, just in the
package-private block further down the class, not next to the public `getX()`/`xProperty()`.

## Naming convention

Component classes follow: `[UniqueName][Role][Element]`, e.g. `AlertDialogView`, `EditorTabViewModel`,
`InfoPopupParams`, `ToolBarPort`. Role examples: `Tab`, `Window`, `Popup`, `Area`, `Panel`, `ToolBar`. Element
examples: `View`, `ViewModel`, `Params`, `Port`, `Config`.

`Composer` methods split into two categories — keep this distinction when adding new component types:
- Lifecycle-managing: `open*`/`close*` (create+add / remove+destroy) and `show*`/`hide*`. The two pairs differ by
  what they manage. `open*`/`close*` manage instances, of which a parent may have several (windows, tabs, dialogs,
  popups): `open*` returns the port of the new instance, `close*` takes the instance to remove. `show*`/`hide*`
  manage the single child that has a fixed place in its parent and is either present or not (a location bar, a
  report): `show*` returns nothing, the child is reached through a getter of the composer, and `hide*` takes no
  argument.
- Structural-only (no lifecycle): `add*`/`remove*`/`replace*`.

| Component | Create + Add | Remove + Destroy | Add Only | Remove Only |
|---|---|---|---|---|
| Window | `openWindow(params)` | `closeWindow(window)` | `addWindow(window)` | `removeWindow(window)` |
| Tab | `openTab(params)` | `closeTab(tab)` | `addTab(tab)` | `removeTab(tab)` |
| Dialog | `openDialog(params)` | `closeDialog(dialog)` | `addDialog(dialog)` | `removeDialog(dialog)` |
| Popup | `openPopup(params)` | `closePopup(popup)` | `addPopup(popup)` | `removePopup(popup)` |
| Page | `openPage(params)` | `closePage(page)` | `addPage(page)` | `removePage(page)` |
| Area | `openArea(params)` | `closeArea(area)` | `addArea(area)` | `removeArea(area)` |

Prefer `create*`-delegating implementations of `open*`/`show*` where the pattern already uses them — it keeps
the created component swappable.

A `Map`-typed field/parameter/local/getter/setter is named `<values>By<key>` (e.g. `Map<FileType, Boolean>
selectionsByType`, `getSelectionsByType()`/`setSelectionsByType(...)`), not `<key><values>` (e.g.
`typeSelections`). The `by`-form reads directly as "which value, keyed by which type of key" at the
declaration site, without having to look at the generic type arguments to tell which side is the key.

State mirroring from ViewModel to View goes through the View binding to the ViewModel's properties directly,
in `bind()` (a plain `.bind()`) or `addListeners()` (`ValueUtils.callAndAddListener`/manual listeners, and any
`wrapper`/`source` property — see Architecture above). The private method that actually pushes a value onto
the real widget/platform uses the `update<X>` verb, e.g. `updateWidth`, `updateMaximized`, `updateTheme` — it
is private and triggered by the View's own listener/binding, never called publicly from outside the View:

- Plain property: `ValueUtils.callAndAddListener(viewModel.xProperty(), (ov, oldV, newV) -> updateX(newV));`
- `wrapper`/`source` property: `updateX(viewModel.getX()); viewModel.xSource().addListener((value) ->
  updateX(value));` — the explicit initial `updateX(...)` call is required because an `ObservableSource` has no
  "current value" to replay to a new subscriber the way a `Property` does.

Command methods — View methods that perform an action rather than mirror ViewModel state — still use an
appropriate action verb, such as `showX`, `hideX`, `scrollToFile`, `selectFile`, `clearX`, or `refreshMenu`.

## Javadoc

Document the contract — what the member does and why a caller would use it — never how it's implemented.
If a sentence just narrates the method body in prose (the steps it performs, the fields it touches along
the way), that's implementation detail the reader can already see by opening the method; cut it. A reader
deciding whether/how to call the member should get what they need without opening its body: what it
returns or does, plus any non-obvious constraint, side effect, or precondition — not a walkthrough.

Target 120-240 characters for the main description (the summary sentence plus any `<p>` continuation)
only — this range does not apply to `@param`/`@return`/`@throws`/`@see`/`{@link}` tags at all. Under 120
characters a javadoc rarely earns its place over just reading the signature; over 240 it has usually
drifted into narrating implementation or into a multi-paragraph essay — shorten it, or split the method
instead of padding its doc further. Avoid `{@link}`/cross-references to other classes or methods where
possible, especially to types from a different module/dependency (patternfx, shellfx, toolkit) — those
references rot silently when the referenced API changes and are harder to notice/fix than one in the same
file.

Accessor methods (get, set, is, xxxProperty) — should not have Javadoc unless they provide information
that is not obvious from the method name and type.

Tags follow a different, simpler rule: keep each tag's description as short as it can be while still
saying what it needs to; the only hard limit on it is the 120-char line length itself (wrap per the
indentation rule below if one line isn't enough). There is no minimum length for a tag.

**Tag coverage.** On `public`/`protected` methods, document every element that appears in the signature —
each `@param`, every checked exception via `@throws`, and so on — as tersely as the 120-char line allows;
a missing tag reads as an oversight on API surface other code depends on. Add `@return` only when the
return value carries semantics beyond what the method name and return type already say — nullability, a
sentinel/special value, which object state it reflects, resource ownership, mutability, a specific format,
or a constraint on the value. Skip `@return` when it would just restate the method name and type (e.g.
`getName()` returning `String` needs no `@return the name`).

On package-private/private methods, add `@param`/`@throws`/etc. only when that specific tag is actually
worth calling out (a non-obvious constraint, a surprising exception) — omitting the routine ones is fine.

Each `@param`, `@return`, `@throws`, and similar tag starts on a new line. The first line holds the tag,
the parameter name (if any), and the start of the description. When the description doesn't fit the
120-char line limit, continue it on the following line(s) using a **fixed 4-space indent relative to the
leading `*`**, not aligned under the start of the description — a fixed indent stays correct regardless of
how long the tag/parameter name is, so it never needs re-indenting when a name changes length:

```java
/**
 * Resolves a file.
 *
 * @param path controls whether the operation should be performed in a
 *     lightweight mode. If {@code false}, additional validation is performed.
 * @param destination specifies the destination used to resolve relative
 *     paths and determine where the resulting files should be stored.
 * @return the resolved file.
 * @throws IOException if the file cannot be resolved.
 */
```

Do not write javadoc on an overriding (`@Override`) method — rule of thumb: the comment belongs only on
the interface method or the parent class method being overridden, not duplicated on every override.

## Code style (Checkstyle)

Checkstyle runs on every `mvn package`/`install` (see Commands above) via the `com.techsenger.checkstyle.config`
artifact (Sun checks-derived, `severity=error`) — a violation fails the build, not just a lint warning. Treat
every rule below as binding when writing or editing Java. `module-info.java` files are exempt from all of it.
Run just this check with `mvn checkstyle:check`, or skip it entirely with `-Dcheckstyle.plugin.skip=true`
or `-P unit-tests`/`-P integration-tests`.

- **Layout**: 120-char line limit, no tabs, no trailing whitespace, file must end with a newline, exactly
  one blank line between the license header and the `package` declaration, no more than 5000 lines/file.
- **Methods**: max 250 non-empty lines, max 8 parameters — both signal you should split the method/introduce
  a parameter object rather than push past them.
- **Imports**: no star imports, no unused imports, no redundant imports.
- **Naming**: standard Java conventions — `PascalCase` types, `camelCase` methods/fields/params/locals,
  `UPPER_SNAKE_CASE` for non-private constants (private constants are exempt, so `private static final` in
  `camelCase`/mixed case is fine).
- **Braces & blocks**: braces required on every `if`/`for`/`while`/etc. (no single-statement bodies without
  `{}`), no empty blocks, no nested blocks, standard left/right-curly placement.
- **Whitespace**: standard spacing around operators/generics/casts/parens (`GenericWhitespace`, `ParenPad`,
  `TypecastParenPad`, `WhitespaceAround`, `WhitespaceAfter`, `NoWhitespaceBefore`/`After`, `OperatorWrap`).
- **Coding**: no empty statements, `equals`/`hashCode` always overridden together, no assignments inside
  expressions (`InnerAssignment`), one variable declaration per statement (no `int a, b;`), simplify boolean
  expressions/returns (`return x == y;` not `if (x == y) return true; else return false;`).
- **Class design**: a class with only private constructors must be `final`; utility classes (only static
  members) must have a private constructor (matches the existing `private Foo() { // empty }` pattern
  already used throughout, e.g. `NavigatorFileIconProvider`); fields should be `private` with accessors
  (`VisibilityModifier`), not exposed directly.
- **Misc**: array brackets on the type, not the variable (`String[] args`, not `String args[]`); long
  literals use uppercase `L` (`100L`, not `100l`).
- **No `TODO` comments** (`TodoComment` module) — since severity is `error`, a matching comment fails the
  build. Don't add new ones; open a tracked issue or just do the work instead.