mod app;
mod nav;
mod store;
mod views;

use app::{App, Msg};
use tao::{
    dpi::LogicalSize,
    event::{Event, WindowEvent},
    event_loop::{ControlFlow, EventLoopBuilder},
    window::WindowBuilder,
};

fn main() -> Result<(), Box<dyn std::error::Error>> {
    let event_loop = EventLoopBuilder::<Msg>::with_user_event().build();
    let window = WindowBuilder::new()
        .with_title("WHAHAHAHA")
        .with_decorations(false)
        .with_inner_size(LogicalSize::new(1100.0, 750.0))
        .build(&event_loop)?;
    let mut app = App::new(window, event_loop.create_proxy())?;

    event_loop.run(move |event, _, flow| {
        *flow = ControlFlow::Wait;
        match event {
            Event::UserEvent(msg) => {
                if !app.handle(msg) {
                    *flow = ControlFlow::Exit;
                }
            }
            Event::WindowEvent { event: WindowEvent::CloseRequested, .. } => {
                *flow = ControlFlow::Exit
            }
            Event::WindowEvent { event: WindowEvent::Resized(_), .. } => app.resize(),
            _ => {}
        }
    });
}
